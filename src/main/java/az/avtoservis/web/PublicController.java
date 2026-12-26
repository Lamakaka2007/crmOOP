package az.avtoservis.web;

import az.avtoservis.model.Location;
import az.avtoservis.model.MapPlace;
import az.avtoservis.model.PublicPlace;
import az.avtoservis.model.RepairOrder;
import az.avtoservis.repository.WorkshopRepository;
import az.avtoservis.service.*;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/** Girişsiz səhifələr: müştərinin təmir səhifəsi, xəritə, giriş və qeydiyyat. */
@Controller
public class PublicController {
    /** Xəritədə hamıya açıq məlumat. Müştəri və pul məlumatı burada yoxdur. */
    record MapPoint(String name, String address, String phone, double lat, double lon, Set<String> brands,
                    double km, String source) {
    }

    private final TrackingService tracking;
    private final PhotoStorage photos;
    private final WorkshopRepository workshops;
    private final WorkshopFinder finder;
    private final AccountService accounts;

    public PublicController(TrackingService tracking, PhotoStorage photos, WorkshopRepository workshops,
                            WorkshopFinder finder, AccountService accounts) {
        this.tracking = tracking;
        this.photos = photos;
        this.workshops = workshops;
        this.finder = finder;
        this.accounts = accounts;
    }

    // ---------- Müştərinin təmir səhifəsi ----------

    @GetMapping("/t/{token}")
    String track(@PathVariable String token, Model model) {
        model.addAttribute("order", tracking.get(token));
        return "track";
    }

    @GetMapping("/t/{token}/version")
    @ResponseBody
    String version(@PathVariable String token) {
        return tracking.get(token).getVersionTag();
    }

    @PostMapping("/t/{token}/items/{itemId}")
    String answer(@PathVariable String token, @PathVariable Long itemId, @RequestParam boolean approved,
                  RedirectAttributes redirect) {
        tracking.answer(token, itemId, approved);
        redirect.addFlashAttribute("info", approved ? "Təsdiqiniz ustaya çatdı" : "İmtinanız qeyd edildi");
        return "redirect:/t/" + token;
    }

    @GetMapping("/t/{token}/photos/{photoId}")
    ResponseEntity<byte[]> photo(@PathVariable String token, @PathVariable Long photoId) {
        RepairOrder order = tracking.get(token);
        return OrderController.photoResponse(order, photoId, photos);
    }

    // ---------- 3D zal ----------

    /** 3D zal: müştəri də baxa bilər, şəxsi məlumat yoxdur. */
    @GetMapping("/showroom/{key}")
    String showroom(@PathVariable String key, Model model) {
        model.addAttribute("show", ShowroomCar.ALL.stream().filter(c -> c.key().equals(key)).findFirst()
                .orElseThrow(NotFoundException::new));
        model.addAttribute("all", ShowroomCar.ALL);
        return "showroom";
    }

    // ---------- Xəritə ----------

    @GetMapping("/map")
    String map(Model model) {
        model.addAttribute("brands", Brands.ALL);
        return "map";
    }

    @GetMapping("/api/workshops")
    @ResponseBody
    List<MapPoint> nearest(@RequestParam double lat, @RequestParam double lon,
                           @RequestParam(required = false) String brand,
                           @RequestParam(defaultValue = "10") double maxKm) {
        Location from = new Location(lat, lon);
        List<MapPlace> all = new ArrayList<>(workshops.findAll());
        all.addAll(PublicPlace.ALL);
        return finder.findNearest(all, from, brand, maxKm).stream()
                .map(w -> new MapPoint(w.getName(), w.getAddress(), w.getPhone(), w.getLocation().getLatitude(),
                        w.getLocation().getLongitude(), w.getBrands(), w.getLocation().distanceKm(from), w.getSource()))
                .toList();
    }

    // ---------- Giriş və qeydiyyat ----------

    @GetMapping("/login")
    String login() { return "login"; }

    @GetMapping("/register")
    String registerForm(Model model) {
        model.addAttribute("brands", Brands.ALL);
        return "register";
    }

    @PostMapping("/register")
    String register(@RequestParam String workshopName, @RequestParam String address, @RequestParam String phone,
                    @RequestParam double lat, @RequestParam double lon,
                    @RequestParam(required = false) List<String> brands,
                    @RequestParam String ownerName, @RequestParam String username, @RequestParam String password,
                    RedirectAttributes redirect) {
        accounts.registerWorkshop(workshopName, address, phone, new Location(lat, lon), brands, ownerName,
                username, password);
        redirect.addFlashAttribute("info", "Servis qeydiyyatdan keçdi. İndi daxil olun");
        return "redirect:/login";
    }
}
