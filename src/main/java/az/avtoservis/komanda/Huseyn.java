package az.avtoservis.komanda;

import az.avtoservis.model.*;

import java.math.BigDecimal;
import java.util.List;

/**
 * Hüseyn: ENCAPSULATION.
 * Sifarişin statusu və pulu private-dır. Onları yalnız RepairOrder-in öz metodları dəyişir.
 */
public class Huseyn {
    public static void main(String[] args) {
        Workshop workshop = new Workshop("Demo Servis", "Bakı", "012-000-00-00", new Location(40.41, 49.87), List.of("Toyota"));
        Customer customer = new Customer(workshop, "Elvin", "050-000-00-10");
        Car car = new Car(customer, "10-AA-001", "Toyota", "Camry", 85000);
        Mechanic mechanic = new Mechanic(workshop, "Rauf", "055-000-00-03", "usta", "hash", "Mühərrik");

        RepairOrder order = new RepairOrder(car, "Yağ dəyişimi");
        System.out.println("Yeni sifariş: " + order.getStatus().getLabel());

        // order.status = OrderStatus.COMPLETED;   // yazmaq olmur: status private-dır

        System.out.println("\n1) Usta təyin etmədən təmirə başlayaq:");
        try {
            order.start();
        } catch (RuleException e) {
            System.out.println("   Xəta: " + e.getMessage());
        }

        System.out.println("\n2) Düzgün ardıcıllıq:");
        order.assign(mechanic);
        System.out.println("   assign() -> " + order.getStatus().getLabel());
        order.start();
        System.out.println("   start()  -> " + order.getStatus().getLabel());

        System.out.println("\n3) Pul da qorunur:");
        order.addAgreed(new ServiceItem("Yağın dəyişdirilməsi", new BigDecimal("30")));
        try {
            order.pay(new BigDecimal("500"));
        } catch (RuleException e) {
            System.out.println("   500 AZN ödəniş. Xəta: " + e.getMessage());
        }
        order.pay(new BigDecimal("20"));
        System.out.println("   20 AZN ödəniş qəbul edildi. Borc: " + order.getDebt() + " AZN");
    }
}
