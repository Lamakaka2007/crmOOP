package az.avtoservis;

import az.avtoservis.model.*;
import az.avtoservis.repository.PartRepository;
import az.avtoservis.service.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.support.TransactionTemplate;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.util.List;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** Bütün tətbiq işə düşür: icazələr, servislərin ayrılması, müştəri linki. */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class WebSecurityTest {
    @Autowired MockMvc mvc;
    @Autowired AccountService accounts;
    @Autowired OrderService orders;
    @Autowired CarService cars;
    @Autowired TrackingService tracking;
    @Autowired PartRepository parts;
    @Autowired TransactionTemplate tx;
    @Autowired JdbcTemplate jdbc;

    private CurrentUser login(String name) { return accounts.loadUserByUsername(name); }

    private RepairOrder newOrder(String mechanicLogin) {
        CurrentUser admin = login("admin");
        Car car = cars.findByPlate(admin, "10AA001").orElseThrow();
        return orders.create(admin, car.getId(), car.getMileage(), "Test", login(mechanicLogin).id());
    }

    private Long firstItem(CurrentUser user, Long orderId) {
        return tx.execute(s -> orders.get(user, orderId).getItems().getFirst().getId());
    }

    @Test
    void everyPageOpensForTheRightRole() throws Exception {
        Long id = newOrder("usta").getId();
        for (String url : List.of("/", "/orders/archive", "/orders/new", "/orders/new?plate=10AA001",
                "/orders/new?plate=55-ZZ-555", "/orders/" + id, "/cars", "/cars?q=10aa", "/stock", "/debts",
                "/report", "/report?days=30", "/team")) {
            mvc.perform(get(url).with(user(login("sahib")))).andExpect(status().isOk());
        }
        for (String url : List.of("/login", "/register", "/map")) {
            mvc.perform(get(url)).andExpect(status().isOk());
        }
        mvc.perform(get("/")).andExpect(status().is3xxRedirection());
    }

    @Test
    void mechanicSeesOwnOrderWithoutMoney() throws Exception {
        CurrentUser usta = login("usta");
        Long own = newOrder("usta").getId();
        Long other = newOrder("usta2").getId();
        mvc.perform(get("/orders/" + own).with(user(usta))).andExpect(status().isOk())
                .andExpect(content().string(not(containsString("Qalıq borc"))));
        mvc.perform(get("/orders/" + other).with(user(usta))).andExpect(status().isNotFound());
        for (String url : List.of("/report", "/debts", "/stock", "/cars", "/team", "/orders/new")) {
            mvc.perform(get(url).with(user(usta))).andExpect(status().isForbidden());
        }
        mvc.perform(post("/orders/" + own + "/payments").param("amount", "1").with(user(usta)).with(csrf()))
                .andExpect(status().isForbidden());
        mvc.perform(get("/report").with(user(login("admin")))).andExpect(status().isForbidden());
    }

    @Test
    void mechanicCannotAgreeInsteadOfCustomer() {
        CurrentUser usta = login("usta");
        Long id = newOrder("usta").getId();
        orders.addService(usta, id, "Əlavə iş", new BigDecimal("50"), true);
        tx.executeWithoutResult(s -> assertThat(orders.get(usta, id).hasPendingItems()).isTrue());
    }

    @Test
    void workshopsAreIsolated() throws Exception {
        CurrentUser stranger = login("sahib2");
        RepairOrder order = newOrder("usta");
        String url = "/orders/" + order.getId();
        mvc.perform(get(url).with(user(stranger))).andExpect(status().isNotFound());
        mvc.perform(get(url + "/version").with(user(stranger))).andExpect(status().isNotFound());
        mvc.perform(post(url + "/start").with(user(stranger)).with(csrf())).andExpect(status().isNotFound());
        mvc.perform(post(url + "/payments").param("amount", "1").with(user(stranger)).with(csrf()))
                .andExpect(status().isNotFound());
        Long carId = cars.findByPlate(login("admin"), "10AA001").orElseThrow().getId();
        mvc.perform(get("/cars/" + carId).with(user(stranger))).andExpect(status().isNotFound());
        mvc.perform(get("/cars").with(user(stranger))).andExpect(content().string(not(containsString("Elvin"))));
        Long partId = parts.findByWorkshopIdOrderByName(login("admin").workshopId()).getFirst().getId();
        mvc.perform(post("/stock/" + partId + "/receive").param("count", "1").with(user(stranger)).with(csrf()))
                .andExpect(status().isNotFound());
    }

    @Test
    void customerApprovesOnlyThroughOwnLink() throws Exception {
        CurrentUser usta = login("usta");
        RepairOrder order = newOrder("usta");
        RepairOrder another = newOrder("usta");
        orders.addService(usta, order.getId(), "Əyləc", new BigDecimal("60"), false);
        Long item = firstItem(usta, order.getId());
        String link = "/t/" + order.getTrackingToken();

        mvc.perform(get(link)).andExpect(status().isOk())
                .andExpect(content().string(containsString("Təsdiq edirəm")))
                .andExpect(content().string(not(containsString("050-000-00-10")))); // telefon göstərilmir
        mvc.perform(get("/t/yanlis-token")).andExpect(status().isNotFound());
        mvc.perform(post(link + "/items/" + item).param("approved", "true")).andExpect(status().isForbidden()); // CSRF
        mvc.perform(post("/t/" + another.getTrackingToken() + "/items/" + item).param("approved", "true").with(csrf()))
                .andExpect(status().isNotFound());
        mvc.perform(post(link + "/items/" + item).param("approved", "true").with(csrf()))
                .andExpect(status().is3xxRedirection());
        tx.executeWithoutResult(s ->
                assertThat(orders.get(usta, order.getId()).getTotal()).isEqualByComparingTo("60"));
    }

    @Test
    void photoIsCheckedAndReadableOnlyByOwner() throws Exception {
        CurrentUser usta = login("usta");
        RepairOrder order = newOrder("usta");
        String url = "/orders/" + order.getId() + "/photos";
        mvc.perform(multipart(url).file(new MockMultipartFile("photo", "a.jpg", "image/jpeg", "<script>".getBytes()))
                .with(user(usta)).with(csrf())).andExpect(flash().attributeExists("error"));
        ByteArrayOutputStream png = new ByteArrayOutputStream();
        ImageIO.write(new BufferedImage(20, 10, BufferedImage.TYPE_INT_ARGB), "png", png);
        mvc.perform(multipart(url).file(new MockMultipartFile("photo", "a.png", "image/png", png.toByteArray()))
                .with(user(usta)).with(csrf())).andExpect(flash().attributeCount(0));
        Long photo = tx.execute(s -> orders.get(usta, order.getId()).getPhotos().getFirst().getId());
        mvc.perform(get("/t/" + order.getTrackingToken() + "/photos/" + photo)).andExpect(status().isOk())
                .andExpect(content().contentType("image/jpeg"));
        mvc.perform(get(url + "/" + photo).with(user(login("sahib2")))).andExpect(status().isNotFound());
    }

    /** İki müştəri eyni anda son hissəni təsdiqləyir: yalnız biri ala bilər. */
    @Test
    void lastPartIsSoldOnce() throws Exception {
        CurrentUser usta = login("usta");
        Long partId = tx.execute(s -> parts.save(new Part(parts.findByWorkshopIdOrderByName(usta.workshopId())
                .getFirst().getWorkshop(), "Son hissə", BigDecimal.ONE, BigDecimal.TEN, 1, 0)).getId());
        List<RepairOrder> two = List.of(newOrder("usta"), newOrder("usta"));
        two.forEach(o -> orders.addPart(usta, o.getId(), partId, 1, false));

        CountDownLatch go = new CountDownLatch(1);
        AtomicInteger sold = new AtomicInteger();
        try (ExecutorService pool = Executors.newFixedThreadPool(2)) {
            for (RepairOrder o : two) {
                Long item = firstItem(usta, o.getId());
                pool.submit(() -> {
                    go.await();
                    try {
                        tracking.answer(o.getTrackingToken(), item, true);
                        sold.incrementAndGet();
                    } catch (RuleException | OptimisticLockingFailureException expected) {
                        // ikinci müştəri xəta görür
                    }
                    return null;
                });
            }
            go.countDown();
        }
        assertThat(sold).hasValue(1);
        assertThat(parts.findById(partId).orElseThrow().getStock()).isZero();
    }

    /** Səhifələr hər statusda və hər rol üçün açılmalıdır. */
    @Test
    void pagesRenderInEveryStatus() throws Exception {
        CurrentUser admin = login("admin");
        CurrentUser usta = login("usta");
        Car car = cars.findByPlate(admin, "10AA001").orElseThrow();
        RepairOrder order = orders.create(admin, car.getId(), car.getMileage(), "", null);
        Long id = order.getId();
        renders(order, admin); // NEW
        orders.assign(admin, id, usta.id());
        renders(order, admin, usta);
        orders.start(usta, id);
        orders.addService(admin, id, "Razılaşdırılmış iş", new BigDecimal("30"), true);
        orders.addService(usta, id, "Gözləyən iş", new BigDecimal("12.50"), false);
        renders(order, admin, usta);
        Long pending = tx.execute(s -> orders.get(usta, id).getItems().getLast().getId());
        tracking.answer(order.getTrackingToken(), pending, false);
        orders.markReady(usta, id);
        renders(order, admin, usta);
        orders.pay(admin, id, new BigDecimal("10"));
        orders.complete(admin, id);
        renders(order, admin, usta);
        mvc.perform(get("/debts").with(user(admin))).andExpect(status().isOk());
        mvc.perform(get("/cars/" + car.getId()).with(user(admin))).andExpect(status().isOk());
        mvc.perform(get("/orders/archive").with(user(usta))).andExpect(status().isOk());

        RepairOrder cancelled = newOrder("usta");
        orders.cancel(admin, cancelled.getId());
        renders(cancelled, admin, usta);
    }

    private void renders(RepairOrder order, CurrentUser... users) throws Exception {
        for (CurrentUser u : users) {
            mvc.perform(get("/orders/" + order.getId()).with(user(u))).andExpect(status().isOk());
            mvc.perform(get("/").with(user(u))).andExpect(status().isOk());
        }
        mvc.perform(get("/t/" + order.getTrackingToken())).andExpect(status().isOk());
    }

    /** H2WithoutChecksDialect-in səbəbi: CHECK qalsa, proqram 30 dəqiqədən sonra yaza bilmir. */
    @Test
    void h2SchemaHasNoCheckConstraints() {
        assertThat(jdbc.queryForObject("select count(*) from information_schema.check_constraints", Integer.class))
                .isZero();
    }

    @Test
    void mapShowsPublicDataOnly() throws Exception {
        mvc.perform(get("/api/workshops").param("lat", "40.385").param("lon", "49.954").param("brand", "Toyota"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Demo Servis Əhmədli"))
                .andExpect(content().string(not(containsString("Elvin"))));
    }

    @Test
    void neftchalaPlacesAreRealAndMarkedAsNotClients() throws Exception {
        mvc.perform(get("/api/workshops").param("lat", "39.3792").param("lon", "49.2478"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(3))
                .andExpect(jsonPath("$[0].source").value("OpenStreetMap"))
                .andExpect(jsonPath("$[0].phone").doesNotExist());
        mvc.perform(get("/api/workshops").param("lat", "39.3792").param("lon", "49.2478").param("brand", "Toyota"))
                .andExpect(jsonPath("$.length()").value(0)); // marka məlum deyilsə, uyğun sayılmır
    }

    @Test
    void carAndPartPicturesAreOnThePages() throws Exception {
        var admin = user(login("admin"));
        mvc.perform(get("/orders/new").param("plate", "10-AA-001").with(admin))
                .andExpect(content().string(containsString("data-model=\"Corolla\"")));
        mvc.perform(get("/stock").with(admin)).andExpect(content().string(containsString("data-part=\"Yağ filtri\"")));
        String page = mvc.perform(get("/cars/models").with(admin)).andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        mvc.perform(get("/cars/models").with(user(login("usta")))).andExpect(status().isForbidden());

        // Səhifədəki hər açarın kataloqda yazısı, fotosu və müəllifi var
        String js = file("/static/js/catalog.js");
        var keys = java.util.regex.Pattern.compile("data-key=\"(\\w+)\"").matcher(page).results().map(r -> r.group(1)).toList();
        assertThat(keys).hasSize(12).allSatisfy(k -> {
            assertThat(js).containsPattern("\n  " + k + ": \\{ name: .*author: '.+', license: .+, source: ");
            mvc.perform(get("/img/cars/" + k + ".jpg")).andExpect(status().isOk());
        });
    }

    @Test
    void showroomIsPublicAndNamesModelAuthors() throws Exception {
        for (var car : az.avtoservis.web.ShowroomCar.ALL) {
            String page = mvc.perform(get("/showroom/" + car.key())).andExpect(status().isOk())
                    .andReturn().getResponse().getContentAsString();
            assertThat(page).contains(car.source(), car.author(), "creativecommons.org/licenses/by/4.0");
            mvc.perform(get("/models/" + car.key() + ".glb")).andExpect(status().isOk())
                    .andExpect(header().string("Cache-Control", "max-age=86400"));
            assertThat(file("/static/js/catalog.js")).contains("show: '" + car.key() + "'");
            assertThat(file("/static/js/3d/showroom.js")).contains("'" + car.key() + "': {");

            // Səhifədəki importmap dəyişsə, CSP onu bloklayar: iz eyni qalmalıdır
            String map = page.replaceAll("(?s).*<script type=\"importmap\">(.*?)</script>.*", "$1");
            byte[] sha = java.security.MessageDigest.getInstance("SHA-256").digest(map.getBytes(java.nio.charset.StandardCharsets.UTF_8));
            assertThat("sha256-" + java.util.Base64.getEncoder().encodeToString(sha))
                    .isEqualTo(az.avtoservis.config.SecurityConfig.IMPORT_MAP_HASH);
        }
        mvc.perform(get("/js/garage.js")).andExpect(header().string("Cache-Control", containsString("no-store")));
        mvc.perform(get("/showroom/yoxdur")).andExpect(status().isNotFound());
        mvc.perform(get("/webjars/three/0.187.0/examples/jsm/loaders/GLTFLoader.js")).andExpect(status().isOk());
    }

    private String file(String path) throws Exception {
        try (var in = getClass().getResourceAsStream(path)) {
            return new String(in.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8);
        }
    }

    @Test
    void ownerRegistersWorkshopAndLogsIn() throws Exception {
        mvc.perform(post("/register").with(csrf()).param("workshopName", "Yeni servis").param("address", "Bakı")
                        .param("phone", "0501112233").param("lat", "40.4").param("lon", "49.9").param("brands", "Kia")
                        .param("ownerName", "Test").param("username", "yeni.sahib").param("password", "uzun-sifre-1"))
                .andExpect(redirectedUrl("/login"));
        mvc.perform(post("/login").with(csrf()).param("username", "Yeni.Sahib").param("password", "uzun-sifre-1"))
                .andExpect(redirectedUrl("/"));
        mvc.perform(get("/report").with(user(login("yeni.sahib")))).andExpect(status().isOk());
        mvc.perform(post("/login").with(csrf()).param("username", "yeni.sahib").param("password", "yanlis"))
                .andExpect(redirectedUrl("/login?error"));
    }
}
