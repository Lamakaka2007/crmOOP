package az.avtoservis.web;

import az.avtoservis.model.*;
import az.avtoservis.service.*;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Controller
public class OrderController {
    private static final String OFFICE = "hasAnyRole('OWNER','ADMIN')"; // ustadan başqa hamı

    private final OrderService orders;
    private final CarService cars;
    private final StockService stock;
    private final AccountService accounts;
    private final PhotoStorage photos;
    private final NotificationSender notifications;
    private final PublicUrl publicUrl;

    public OrderController(OrderService orders, CarService cars, StockService stock, AccountService accounts,
                           PhotoStorage photos, NotificationSender notifications, PublicUrl publicUrl) {
        this.orders = orders;
        this.cars = cars;
        this.stock = stock;
        this.accounts = accounts;
        this.photos = photos;
        this.notifications = notifications;
        this.publicUrl = publicUrl;
    }

    @GetMapping("/")
    String board(@AuthenticationPrincipal CurrentUser user, Model model) {
        model.addAttribute("orders", orders.active(user));
        model.addAttribute("columns",
                List.of(OrderStatus.NEW, OrderStatus.ASSIGNED, OrderStatus.IN_PROGRESS, OrderStatus.READY));
        return "board";
    }

    @GetMapping("/orders/archive")
    String archive(@AuthenticationPrincipal CurrentUser user, Model model) {
        model.addAttribute("orders", orders.archive(user));
        return "archive";
    }

    /** Əvvəl nömrə yazılır. Maşın tanışdırsa məlumatı açılır, deyilsə qeydiyyat forması gəlir. */
    @GetMapping("/orders/new")
    String newOrder(@AuthenticationPrincipal CurrentUser user, @RequestParam(required = false) String plate,
                    Model model) {
        if (plate != null && !plate.isBlank()) {
            try {
                model.addAttribute("plate", Car.normalizePlate(plate));
                Optional<Car> car = cars.findByPlate(user, plate);
                car.ifPresent(c -> model.addAttribute("car", c));
            } catch (RuleException e) {
                model.addAttribute("error", e.getMessage());
            }
        }
        model.addAttribute("mechanics", accounts.mechanics(user));
        model.addAttribute("brands", Brands.ALL);
        return "order-new";
    }

    @PostMapping("/orders")
    @PreAuthorize(OFFICE)
    String create(@AuthenticationPrincipal CurrentUser user,
                  @RequestParam(required = false) Long carId,
                  @RequestParam(required = false) String customerName,
                  @RequestParam(required = false) String phone,
                  @RequestParam(required = false) String plate,
                  @RequestParam(required = false) String brand,
                  @RequestParam(required = false) String model,
                  @RequestParam int mileage,
                  @RequestParam(required = false) String complaint,
                  @RequestParam(required = false) Long mechanicId) {
        Long id = carId != null ? carId
                : cars.register(user, customerName, phone, plate, brand, model, mileage).getId();
        return page(orders.create(user, id, mileage, complaint, mechanicId).getId());
    }

    @GetMapping("/orders/{id}")
    String order(@AuthenticationPrincipal CurrentUser user, @PathVariable Long id, Model model,
                 HttpServletRequest request) {
        RepairOrder order = orders.get(user, id);
        String link = publicUrl.tracking(request, order.getTrackingToken());
        model.addAttribute("order", order);
        model.addAttribute("trackingUrl", link);
        model.addAttribute("qr", QrCode.svg(link));
        model.addAttribute("parts", stock.list(user));
        if (order.getDebt().signum() > 0) {
            model.addAttribute("debtQuestion", "Müştərinin " + Money.format(order.getDebt())
                    + " borcu qalır. Maşın borcla təhvil verilsin?");
        }
        model.addAttribute("mechanics", accounts.mechanics(user));
        return "order";
    }

    @GetMapping("/orders/{id}/version")
    @ResponseBody
    String version(@AuthenticationPrincipal CurrentUser user, @PathVariable Long id) {
        return orders.get(user, id).getVersionTag();
    }

    @PostMapping("/orders/{id}/assign")
    @PreAuthorize(OFFICE)
    String assign(@AuthenticationPrincipal CurrentUser user, @PathVariable Long id, @RequestParam Long mechanicId) {
        orders.assign(user, id, mechanicId);
        return page(id);
    }

    @PostMapping("/orders/{id}/start")
    String start(@AuthenticationPrincipal CurrentUser user, @PathVariable Long id) {
        orders.start(user, id);
        return page(id);
    }

    @PostMapping("/orders/{id}/ready")
    String ready(@AuthenticationPrincipal CurrentUser user, @PathVariable Long id) {
        orders.markReady(user, id);
        return page(id);
    }

    @PostMapping("/orders/{id}/complete")
    @PreAuthorize(OFFICE)
    String complete(@AuthenticationPrincipal CurrentUser user, @PathVariable Long id) {
        orders.complete(user, id);
        return page(id);
    }

    @PostMapping("/orders/{id}/cancel")
    @PreAuthorize(OFFICE)
    String cancel(@AuthenticationPrincipal CurrentUser user, @PathVariable Long id) {
        orders.cancel(user, id);
        return page(id);
    }

    @PostMapping("/orders/{id}/services")
    String addService(@AuthenticationPrincipal CurrentUser user, @PathVariable Long id, @RequestParam String name,
                      @RequestParam BigDecimal fee, @RequestParam(defaultValue = "false") boolean agreed) {
        orders.addService(user, id, name, fee, agreed);
        return page(id);
    }

    @PostMapping("/orders/{id}/parts")
    String addPart(@AuthenticationPrincipal CurrentUser user, @PathVariable Long id, @RequestParam Long partId,
                   @RequestParam int quantity, @RequestParam(defaultValue = "false") boolean agreed) {
        orders.addPart(user, id, partId, quantity, agreed);
        return page(id);
    }

    @PostMapping("/orders/{id}/items/{itemId}/remove")
    @PreAuthorize(OFFICE)
    String removeItem(@AuthenticationPrincipal CurrentUser user, @PathVariable Long id, @PathVariable Long itemId) {
        orders.removeItem(user, id, itemId);
        return page(id);
    }

    @PostMapping("/orders/{id}/payments")
    @PreAuthorize(OFFICE)
    String pay(@AuthenticationPrincipal CurrentUser user, @PathVariable Long id, @RequestParam BigDecimal amount) {
        orders.pay(user, id, amount);
        return page(id);
    }

    @PostMapping("/orders/{id}/photos")
    String addPhoto(@AuthenticationPrincipal CurrentUser user, @PathVariable Long id,
                    @RequestParam MultipartFile photo, @RequestParam(required = false) String caption)
            throws IOException {
        orders.addPhoto(user, id, photo.getBytes(), caption);
        return page(id);
    }

    @GetMapping("/orders/{id}/photos/{photoId}")
    ResponseEntity<byte[]> photo(@AuthenticationPrincipal CurrentUser user, @PathVariable Long id,
                                 @PathVariable Long photoId) {
        return photoResponse(orders.get(user, id), photoId, photos);
    }

    @PostMapping("/orders/{id}/notify")
    String notifyCustomer(@AuthenticationPrincipal CurrentUser user, @PathVariable Long id,
                          HttpServletRequest request, RedirectAttributes redirect) {
        RepairOrder order = orders.get(user, id);
        String text = "Salam! " + order.getWorkshop().getName() + ": " + order.getCar().getInfo() + ". "
                + (order.hasPendingItems() ? "Əlavə iş üçün təsdiqiniz lazımdır."
                : "Status: " + order.getStatus().getLabel() + ".")
                + " Ətraflı: " + publicUrl.tracking(request, order.getTrackingToken());
        NotificationSender.Delivery delivery = notifications.send(order.getCar().getCustomer().getPhone(), text);
        if (delivery.link() != null) {
            return "redirect:" + delivery.link();
        }
        redirect.addFlashAttribute("info", delivery.info());
        return page(id);
    }

    static ResponseEntity<byte[]> photoResponse(RepairOrder order, Long photoId, PhotoStorage storage) {
        OrderPhoto photo = order.getPhotos().stream().filter(p -> p.getId().equals(photoId)).findFirst()
                .orElseThrow(NotFoundException::new);
        return ResponseEntity.ok().contentType(MediaType.IMAGE_JPEG)
                .cacheControl(CacheControl.maxAge(java.time.Duration.ofDays(1)).cachePrivate())
                .body(storage.load(photo.getFileName()));
    }

    private static String page(Long id) { return "redirect:/orders/" + id; }
}
