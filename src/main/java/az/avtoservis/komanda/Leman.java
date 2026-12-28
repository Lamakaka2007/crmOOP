package az.avtoservis.komanda;

import az.avtoservis.model.*;

import java.math.BigDecimal;
import java.util.List;

/**
 * Ləman: POLYMORPHISM.
 * Eyni getPrice() çağırışı: xidmət və hissə qiyməti fərqli hesablayır.
 */
public class Leman {
    public static void main(String[] args) {
        Workshop workshop = new Workshop("Demo Servis", "Bakı", "012-000-00-00", new Location(40.41, 49.87), List.of("Kia"));
        Part filter = new Part(workshop, "Yağ filtri", new BigDecimal("8"), new BigDecimal("12"), 10, 3);

        OrderItem service = new ServiceItem("Yağın dəyişdirilməsi", new BigDecimal("30")); // sabit qiymət
        OrderItem part = new PartItem(filter, 2);                                          // 12 x 2

        System.out.println("1) Eyni metod, fərqli hesab:");
        BigDecimal total = BigDecimal.ZERO;
        for (OrderItem item : List.of(service, part)) {
            System.out.println("   " + item.getClass().getSimpleName() + ": " + item.getName() + ", " + item.getPrice() + " AZN");
            total = total.add(item.getPrice()); // növünü soruşmuruq, if yoxdur
        }
        System.out.println("   Cəmi: " + total + " AZN");

        System.out.println("\n2) Təsdiqdən sonra da hər növ özünü fərqli aparır:");
        Customer customer = new Customer(workshop, "Nigar", "050-000-00-11");
        RepairOrder order = new RepairOrder(new Car(customer, "90-BB-222", "Kia", "Sportage", 61200), "Yağ dəyişimi");
        System.out.println("   Anbarda filtr: " + filter.getStock());
        order.addAgreed(service);
        System.out.println("   Xidmət təsdiqləndi, filtr: " + filter.getStock());
        order.addAgreed(part);
        System.out.println("   Hissə təsdiqləndi, filtr: " + filter.getStock());
    }
}
