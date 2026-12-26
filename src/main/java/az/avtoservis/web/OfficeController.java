package az.avtoservis.web;

import az.avtoservis.service.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.util.List;

/** Maşınlar, anbar, borclar, hesabat və komanda. İcazələr SecurityConfig-dədir. */
@Controller
public class OfficeController {
    private final CarService cars;
    private final StockService stock;
    private final ReportService reports;
    private final AccountService accounts;

    public OfficeController(CarService cars, StockService stock, ReportService reports, AccountService accounts) {
        this.cars = cars;
        this.stock = stock;
        this.reports = reports;
        this.accounts = accounts;
    }

    @GetMapping("/cars")
    String cars(@AuthenticationPrincipal CurrentUser user, @RequestParam(defaultValue = "") String q, Model model) {
        model.addAttribute("q", q);
        model.addAttribute("cars", cars.search(user, q));
        return "cars";
    }

    /** Bütün maşın fotoları və hissələr bir səhifədə. Açarlar js/catalog.js-dəki MODELS ilə eynidir. */
    @GetMapping("/cars/models")
    String models(Model model) {
        model.addAttribute("cars", List.of("camry", "bmwf10", "corolla", "prado", "prius", "sportage", "elantra", "rx350",
                "eclass", "bmw5", "vaz2107", "transit"));
        model.addAttribute("parts", List.of("Yağ filtri", "Mühərrik yağı", "Əyləc bəndi", "Akkumulyator", "Fara lampası",
                "Alışdırma şamı", "Əyləc diski", "Hava filtri", "Amortizator", "Təkər", "Kəmər"));
        return "models";
    }

    @GetMapping("/cars/{id}")
    String car(@AuthenticationPrincipal CurrentUser user, @PathVariable Long id, Model model) {
        model.addAttribute("car", cars.get(user, id));
        return "car";
    }

    @GetMapping("/stock")
    String stock(@AuthenticationPrincipal CurrentUser user, Model model) {
        model.addAttribute("parts", stock.list(user));
        return "stock";
    }

    @PostMapping("/stock")
    String addPart(@AuthenticationPrincipal CurrentUser user, @RequestParam String name,
                   @RequestParam BigDecimal purchasePrice, @RequestParam BigDecimal salePrice,
                   @RequestParam int count, @RequestParam int minStock, RedirectAttributes redirect) {
        stock.create(user, name, purchasePrice, salePrice, count, minStock);
        redirect.addFlashAttribute("info", "Hissə anbara əlavə edildi");
        return "redirect:/stock";
    }

    @PostMapping("/stock/{id}/receive")
    String receive(@AuthenticationPrincipal CurrentUser user, @PathVariable Long id, @RequestParam int count,
                   RedirectAttributes redirect) {
        stock.receive(user, id, count);
        redirect.addFlashAttribute("info", "Anbar yeniləndi");
        return "redirect:/stock";
    }

    @GetMapping("/debts")
    String debts(@AuthenticationPrincipal CurrentUser user, Model model) {
        var debtors = reports.debtors(user);
        model.addAttribute("orders", debtors);
        model.addAttribute("total", ReportService.sum(debtors.stream().map(o -> o.getDebt()).toList()));
        return "debts";
    }

    @GetMapping("/report")
    String report(@AuthenticationPrincipal CurrentUser user, @RequestParam(defaultValue = "14") int days,
                  Model model) {
        int period = days == 7 || days == 30 ? days : 14;
        model.addAttribute("days", period);
        model.addAttribute("report", reports.build(user, period));
        return "report";
    }

    @GetMapping("/team")
    String team(@AuthenticationPrincipal CurrentUser user, Model model) {
        model.addAttribute("team", accounts.team(user));
        return "team";
    }

    @PostMapping("/team")
    String addEmployee(@AuthenticationPrincipal CurrentUser user, @RequestParam String position,
                       @RequestParam String name, @RequestParam String phone,
                       @RequestParam(required = false) String specialty, @RequestParam String username,
                       @RequestParam String password, RedirectAttributes redirect) {
        accounts.addEmployee(user, position, name, phone, specialty, username, password);
        redirect.addFlashAttribute("info", "İşçi əlavə edildi");
        return "redirect:/team";
    }
}
