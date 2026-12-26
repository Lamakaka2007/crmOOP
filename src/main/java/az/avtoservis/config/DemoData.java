package az.avtoservis.config;

import az.avtoservis.model.*;
import az.avtoservis.repository.*;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/** Boş demo bazasını uydurma məlumatla doldurur. Pilot rejimində işləmir. */
@Component
@ConditionalOnProperty(name = "app.demo", havingValue = "true")
public class DemoData implements ApplicationRunner {
    private static final String PASSWORD = "demo1234";

    private final WorkshopRepository workshops;
    private final EmployeeRepository employees;
    private final CustomerRepository customers;
    private final CarRepository cars;
    private final PartRepository parts;
    private final RepairOrderRepository orders;
    private final PasswordEncoder encoder;

    public DemoData(WorkshopRepository workshops, EmployeeRepository employees, CustomerRepository customers,
                    CarRepository cars, PartRepository parts, RepairOrderRepository orders,
                    PasswordEncoder encoder) {
        this.workshops = workshops;
        this.employees = employees;
        this.customers = customers;
        this.cars = cars;
        this.parts = parts;
        this.orders = orders;
        this.encoder = encoder;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (workshops.count() > 0) {
            return;
        }
        Workshop main = workshop("Demo Servis Əhmədli", "Əhmədli, nümunə küçə 1", 40.3880, 49.9580,
                "Toyota", "Kia", "Hyundai", "Lexus");
        Workshop second = workshop("Demo Servis Nərimanov", "Nərimanov, nümunə küçə 2", 40.4052, 49.8690,
                "BMW", "Mercedes-Benz", "Toyota");
        workshop("Demo Servis Həzi Aslanov", "Həzi Aslanov, nümunə küçə 3", 40.3745, 49.9560,
                "LADA", "Opel", "Chevrolet");
        workshop("Demo Servis Xalqlar", "Xalqlar Dostluğu, nümunə küçə 4", 40.3990, 49.9500,
                "Toyota", "Nissan", "Mazda");
        workshop("Demo Servis 20 Yanvar", "20 Yanvar, nümunə küçə 5", 40.4030, 49.8060,
                "Volkswagen", "Audi", "BMW");
        workshop("Demo Servis Sumqayıt", "Sumqayıt, nümunə küçə 6", 40.5880, 49.6700,
                "Toyota", "LADA", "Hyundai");

        String hash = encoder.encode(PASSWORD);
        employees.save(new Owner(main, "Kənan", "050-000-00-01", "sahib", hash));
        employees.save(new Admin(main, "Aysel", "050-000-00-02", "admin", hash));
        Mechanic rauf = employees.save(new Mechanic(main, "Rauf", "055-000-00-03", "usta", hash, "Mühərrik"));
        Mechanic samir = employees.save(new Mechanic(main, "Samir", "055-000-00-04", "usta2", hash, "Elektrik"));
        employees.save(new Owner(second, "Orxan", "050-000-00-05", "sahib2", hash));

        Part filter = part(main, "Yağ filtri", "8", "12", 14, 5);
        Part oil = part(main, "Mühərrik yağı 5W-30, 4 L", "38", "52", 12, 4);
        Part pads = part(main, "Əyləc bəndi, ön (dəst)", "42", "60", 5, 2);
        Part battery = part(main, "Akkumulyator 60 Ah", "120", "155", 4, 2);
        Part bulb = part(main, "Fara lampası H7", "5", "9", 3, 4); // az qalıb
        part(main, "Alışdırma şamı", "7", "12", 16, 4);
        part(main, "Əyləc diski, ön", "55", "80", 4, 2);
        part(main, "Hava filtri", "9", "15", 8, 3);
        part(main, "Amortizator, ön", "70", "98", 4, 2);
        part(main, "Təkər 205/55 R16", "95", "125", 8, 4);
        part(main, "Kəmər, generator", "14", "22", 5, 2);

        Car corolla = car(main, "Elvin", "050-000-00-10", "10-AA-001", "Toyota", "Corolla", 85000);
        Car sportage = car(main, "Nigar", "050-000-00-11", "90-BB-222", "Kia", "Sportage", 61200);
        Car elantra = car(main, "Tural", "070-000-00-12", "77-CC-333", "Hyundai", "Elantra", 132400);
        Car rx = car(main, "Səbinə", "055-000-00-13", "99-DD-444", "Lexus", "RX 350", 98700);
        Car prado = car(main, "Vüsal", "051-000-00-14", "10-EE-555", "Toyota", "Prado", 210300);
        Car camry = car(main, "Rəşad", "055-000-00-15", "10-RR-040", "Toyota", "Camry XV40", 243800);
        Car bmw = car(main, "Fuad", "070-000-00-16", "90-FF-010", "BMW", "520d F10", 187500);

        // Keçmiş sifarişlər: hesabat və tarixçə boş olmasın
        past(corolla, rauf, 13, "Yağ dəyişimi", "42", new ServiceItem("Yağın dəyişdirilməsi", azn("30")),
                new PartItem(filter, 1));
        past(prado, rauf, 11, "Əyləcdən səs gəlir", "95", new ServiceItem("Əyləc bəndinin dəyişdirilməsi", azn("35")),
                new PartItem(pads, 1));
        past(elantra, samir, 8, "Mühərrik işə düşmür", "120", new ServiceItem("Elektrik diaqnostikası", azn("25")),
                new PartItem(battery, 1)); // 60 AZN borc qalır
        past(rx, rauf, 6, "Planlı baxış", "104", new ServiceItem("Tam texniki baxış", azn("40")),
                new PartItem(oil, 1), new PartItem(filter, 1));
        past(sportage, samir, 3, "Fara yanmır", "24", new ServiceItem("Lampanın dəyişdirilməsi", azn("15")),
                new PartItem(bulb, 1));
        past(prado, rauf, 1, "Yağ dəyişimi", "60", new ServiceItem("Yağın dəyişdirilməsi", azn("30")),
                new PartItem(oil, 1), new PartItem(filter, 1)); // 34 AZN borc qalır

        // Açıq sifarişlər: iş lövhəsi dolu görünsün. 10-AA-001 demo üçün boş saxlanılıb
        RepairOrder fresh = new RepairOrder(rx, "Kondisioner zəif soyudur");
        fresh.log("Aysel (Administrator)", "Sifariş açıldı", true);
        RepairOrder camryOrder = new RepairOrder(camry, "Ön asqıdan səs gəlir");
        camryOrder.log("Aysel (Administrator)", "Sifariş açıldı", true);
        RepairOrder bmwOrder = new RepairOrder(bmw, "Yağ dəyişimi və baxış");
        bmwOrder.log("Aysel (Administrator)", "Sifariş açıldı", true);
        RepairOrder working = new RepairOrder(sportage, "Texniki baxış");
        working.log("Aysel (Administrator)", "Sifariş açıldı", true);
        working.assign(rauf);
        working.log("Aysel (Administrator)", "Usta təyin edildi: Rauf", true);
        working.addAgreed(new ServiceItem("Texniki baxış", azn("40")));
        working.log("Aysel (Administrator)", "Müştəri ilə yerində razılaşdırıldı: Texniki baxış, 40 AZN", true);
        working.start();
        working.log("Rauf (Usta)", "Təmir başladı", true);
        orders.saveAll(List.of(fresh, camryOrder, bmwOrder, working));
    }

    private void past(Car car, Mechanic mechanic, int daysAgo, String complaint, String paid, OrderItem... items) {
        LocalDateTime opened = LocalDate.now().minusDays(daysAgo).atTime(10, 15);
        RepairOrder order = new RepairOrder(car, complaint, opened);
        order.assign(mechanic);
        order.start();
        for (OrderItem item : items) {
            order.addAgreed(item);
        }
        order.markReady();
        order.pay(azn(paid), opened.plusHours(5));
        order.complete(opened.plusHours(5));
        orders.save(order);
    }

    private Workshop workshop(String name, String address, double lat, double lon, String... brands) {
        return workshops.save(new Workshop(name, address, "012-000-00-00", new Location(lat, lon), List.of(brands)));
    }

    private Part part(Workshop w, String name, String cost, String price, int stock, int min) {
        return parts.save(new Part(w, name, azn(cost), azn(price), stock, min));
    }

    private Car car(Workshop w, String customer, String phone, String plate, String brand, String model, int km) {
        Customer owner = customers.save(new Customer(w, customer, phone));
        return cars.save(new Car(owner, plate, brand, model, km));
    }

    private static BigDecimal azn(String amount) { return new BigDecimal(amount); }
}
