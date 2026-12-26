package az.avtoservis;

import az.avtoservis.model.*;
import az.avtoservis.service.WhatsAppLinkSender;
import az.avtoservis.service.WorkshopFinder;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Biznes qaydaları: bazasız və Spring-siz, yalnız obyektlər. */
class OrderRulesTest {
    private Workshop workshop;
    private Mechanic mechanic;
    private Part filter;
    private Car car;
    private RepairOrder order;

    @BeforeEach
    void setUp() {
        workshop = shop("Test", 40.388, 49.958, "Toyota");
        mechanic = new Mechanic(workshop, "Rauf", "055-000-00-00", "rauf", "x", "Mühərrik");
        filter = new Part(workshop, "Yağ filtri", azn("8"), azn("12"), 10, 2);
        car = new Car(new Customer(workshop, "Elvin", "0500000000"), "10aa001", "Toyota", "Corolla", 85000);
        order = new RepairOrder(car, "Yağ");
    }

    @Test
    void presentationExample() { // təqdimatdakı misal: 42 AZN, 22 AZN borc, 9 filtr
        order.assign(mechanic);
        order.start();
        order.addAgreed(new ServiceItem("Yağın dəyişdirilməsi", azn("30")));
        order.addAgreed(new PartItem(filter, 1));
        order.markReady();
        assertThat(order.getTotal()).isEqualByComparingTo("42");
        order.pay(azn("20"));
        assertThat(order.getDebt()).isEqualByComparingTo("22");
        order.pay(azn("22"));
        order.complete();
        assertThat(order.getStatus()).isEqualTo(OrderStatus.COMPLETED);
        assertThat(filter.getStock()).isEqualTo(9);
    }

    @Test
    void unapprovedWorkCostsNothingAndKeepsStock() {
        OrderItem item = new PartItem(filter, 2);
        order.propose(item);
        assertThat(order.getTotal()).isEqualByComparingTo("0");
        assertThat(filter.getStock()).isEqualTo(10);
        order.approve(item);
        assertThat(order.getTotal()).isEqualByComparingTo("24");
        assertThat(filter.getStock()).isEqualTo(8);
        assertThatThrownBy(() -> order.reject(item)).isInstanceOf(RuleException.class); // cavab bir dəfə verilir
    }

    @Test
    void rejectedWorkStaysOutOfBill() {
        OrderItem item = new PartItem(filter, 2);
        order.propose(item);
        order.reject(item);
        assertThat(order.getTotal()).isEqualByComparingTo("0");
        assertThat(filter.getStock()).isEqualTo(10);
    }

    @Test
    void failedApprovalChangesNothing() {
        OrderItem item = new PartItem(filter, 10);
        order.propose(item);
        filter.reduceStock(5); // bu arada başqası götürüb
        assertThatThrownBy(() -> order.approve(item)).isInstanceOf(RuleException.class);
        assertThat(item.isPending()).isTrue();
        assertThat(filter.getStock()).isEqualTo(5);
    }

    @Test
    void statusStepsCannotBeSkipped() {
        assertThatThrownBy(order::start).isInstanceOf(RuleException.class);
        order.assign(mechanic);
        order.start();
        assertThatThrownBy(order::markReady).isInstanceOf(RuleException.class); // iş yoxdur
        order.propose(new ServiceItem("Baxış", azn("10")));
        assertThatThrownBy(order::markReady).isInstanceOf(RuleException.class); // cavab gözlənilir
        assertThatThrownBy(order::complete).isInstanceOf(RuleException.class);
    }

    @Test
    void carMayLeaveWithDebtButOverpaymentIsRefused() {
        order.addAgreed(new ServiceItem("Baxış", azn("50")));
        order.assign(mechanic);
        order.start();
        order.markReady();
        order.pay(azn("20"));
        order.complete();
        assertThat(order.getDebt()).isEqualByComparingTo("30");
        assertThatThrownBy(() -> order.pay(azn("31"))).isInstanceOf(RuleException.class);
        assertThatThrownBy(() -> order.pay(azn("-1"))).isInstanceOf(RuleException.class);
        order.pay(azn("30"));
        assertThat(order.getDebt()).isEqualByComparingTo("0");
    }

    @Test
    void removeAndCancelReturnPartsToStock() {
        OrderItem item = new PartItem(filter, 3);
        order.addAgreed(item);
        order.remove(item);
        assertThat(filter.getStock()).isEqualTo(10);
        order.addAgreed(new PartItem(filter, 4));
        order.cancel();
        assertThat(filter.getStock()).isEqualTo(10);
    }

    @Test
    void paidWorkCannotBeRemoved() {
        OrderItem item = new ServiceItem("Baxış", azn("50"));
        order.addAgreed(item);
        order.pay(azn("10"));
        assertThatThrownBy(() -> order.remove(item)).isInstanceOf(RuleException.class);
        assertThatThrownBy(order::cancel).isInstanceOf(RuleException.class);
    }

    @Test
    void stockAndMileageRules() {
        assertThatThrownBy(() -> filter.reduceStock(11)).isInstanceOf(RuleException.class);
        assertThatThrownBy(() -> filter.reduceStock(-1)).isInstanceOf(RuleException.class);
        assertThatThrownBy(() -> car.updateMileage(84999)).isInstanceOf(RuleException.class);
    }

    @Test
    void plateAndPhoneAreNormalized() {
        assertThat(car.getPlate()).isEqualTo("10-AA-001");
        assertThat(PhoneNumber.normalize("+994 50 123 45 67")).isEqualTo("050-123-45-67");
        assertThat(PhoneNumber.normalize("0501234567")).isEqualTo("050-123-45-67");
        assertThatThrownBy(() -> PhoneNumber.normalize("123")).isInstanceOf(RuleException.class);
    }

    @Test
    void finderFiltersByBrandAndSortsByDistance() {
        Workshop b = shop("B", 40.395, 49.970, "Toyota", "Kia");
        Workshop c = shop("C", 40.386, 49.955, "BMW");
        List<MapPlace> found = new WorkshopFinder()
                .findNearest(List.of(b, c, workshop), new Location(40.385, 49.954), "Toyota", 5);
        assertThat(found).containsExactly(workshop, b);
    }

    @Test
    void whatsAppLinkIsEncoded() {
        assertThat(new WhatsAppLinkSender().send("050-123-45-67", "Hazır & 100%").link())
                .isEqualTo("https://wa.me/994501234567?text=Haz%C4%B1r%20%26%20100%25");
    }

    private static Workshop shop(String name, double lat, double lon, String... brands) {
        return new Workshop(name, "Bakı", "0120000000", new Location(lat, lon), List.of(brands));
    }

    private static BigDecimal azn(String value) { return new BigDecimal(value); }
}
