package az.avtoservis.service;

import az.avtoservis.model.*;
import az.avtoservis.repository.*;
import org.springframework.data.domain.Limit;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

/** Servis işçisinin sifarişlə etdiyi hər şey. Qaydaların özü RepairOrder-dədir. */
@Service
@Transactional
public class OrderService {
    public static final Set<OrderStatus> ACTIVE =
            Set.of(OrderStatus.NEW, OrderStatus.ASSIGNED, OrderStatus.IN_PROGRESS, OrderStatus.READY);
    private static final Set<OrderStatus> CLOSED = Set.of(OrderStatus.COMPLETED, OrderStatus.CANCELLED);

    private final RepairOrderRepository orders;
    private final CarRepository cars;
    private final EmployeeRepository employees;
    private final PartRepository parts;
    private final PhotoStorage photoStorage;

    public OrderService(RepairOrderRepository orders, CarRepository cars, EmployeeRepository employees,
                        PartRepository parts, PhotoStorage photoStorage) {
        this.orders = orders;
        this.cars = cars;
        this.employees = employees;
        this.parts = parts;
        this.photoStorage = photoStorage;
    }

    // ---------- Oxumaq ----------

    @Transactional(readOnly = true)
    public List<RepairOrder> active(CurrentUser user) {
        return orders.findByWorkshopIdAndStatusInOrderByIdDesc(user.workshopId(), ACTIVE).stream()
                .filter(o -> canSee(user, o)).toList();
    }

    @Transactional(readOnly = true)
    public List<RepairOrder> archive(CurrentUser user) {
        return orders.findByWorkshopIdAndStatusInOrderByIdDesc(user.workshopId(), CLOSED, Limit.of(100)).stream()
                .filter(o -> canSee(user, o)).toList();
    }

    @Transactional(readOnly = true)
    public RepairOrder get(CurrentUser user, Long orderId) {
        return orders.findByIdAndWorkshopId(orderId, user.workshopId())
                .filter(o -> canSee(user, o))
                .orElseThrow(NotFoundException::new);
    }

    /** Usta yalnız özünə verilmiş sifarişləri görür. */
    private boolean canSee(CurrentUser user, RepairOrder order) {
        return !user.isMechanic()
                || (order.getMechanic() != null && order.getMechanic().getId().equals(user.id()));
    }

    private RepairOrder lock(CurrentUser user, Long orderId) {
        return orders.lockByIdAndWorkshopId(orderId, user.workshopId())
                .filter(o -> canSee(user, o))
                .orElseThrow(NotFoundException::new);
    }

    // ---------- Status ----------

    public RepairOrder create(CurrentUser user, Long carId, int mileage, String complaint, Long mechanicId) {
        Car car = cars.findByIdAndWorkshopId(carId, user.workshopId()).orElseThrow(NotFoundException::new);
        car.updateMileage(mileage);
        RepairOrder order = new RepairOrder(car, complaint);
        order.log(user.signature(), "Sifariş açıldı", true);
        orders.save(order);
        if (mechanicId != null) {
            assign(user, order, mechanicId);
        }
        return order;
    }

    public void assign(CurrentUser user, Long orderId, Long mechanicId) {
        assign(user, lock(user, orderId), mechanicId);
    }

    private void assign(CurrentUser user, RepairOrder order, Long mechanicId) {
        Mechanic mechanic = employees.findMechanic(mechanicId, user.workshopId())
                .orElseThrow(NotFoundException::new);
        order.assign(mechanic);
        order.log(user.signature(), "Usta təyin edildi: " + mechanic.getName(), true);
    }

    public void start(CurrentUser user, Long orderId) {
        RepairOrder order = lock(user, orderId);
        order.start();
        order.log(user.signature(), "Təmir başladı", true);
    }

    public void markReady(CurrentUser user, Long orderId) {
        RepairOrder order = lock(user, orderId);
        order.markReady();
        order.log(user.signature(), "Maşın hazırdır", true);
    }

    public void complete(CurrentUser user, Long orderId) {
        RepairOrder order = lock(user, orderId);
        order.complete();
        order.log(user.signature(), "Maşın təhvil verildi", true);
    }

    public void cancel(CurrentUser user, Long orderId) {
        RepairOrder order = lock(user, orderId);
        order.cancel();
        order.log(user.signature(), "Sifariş ləğv edildi", true);
    }

    // ---------- İşlər ----------

    public void addService(CurrentUser user, Long orderId, String name, BigDecimal fee, boolean agreed) {
        add(user, orderId, new ServiceItem(name, fee), agreed);
    }

    public void addPart(CurrentUser user, Long orderId, Long partId, int quantity, boolean agreed) {
        Part part = parts.findByIdAndWorkshopId(partId, user.workshopId()).orElseThrow(NotFoundException::new);
        add(user, orderId, new PartItem(part, quantity), agreed);
    }

    private void add(CurrentUser user, Long orderId, OrderItem item, boolean agreed) {
        RepairOrder order = lock(user, orderId);
        String line = item.getName() + ", " + Money.format(item.getPrice());
        if (agreed && !user.isMechanic()) { // usta müştərinin yerinə razılıq verə bilməz
            order.addAgreed(item);
            order.log(user.signature(), "Müştəri ilə yerində razılaşdırıldı: " + line, true);
        } else {
            order.propose(item);
            order.log(user.signature(), "Müştərinin təsdiqinə göndərildi: " + line, true);
        }
    }

    public void removeItem(CurrentUser user, Long orderId, Long itemId) {
        RepairOrder order = lock(user, orderId);
        OrderItem item = findItem(order, itemId);
        order.remove(item);
        order.log(user.signature(), "Hesabdan silindi: " + item.getName() + ", " + Money.format(item.getPrice()), true);
    }

    static OrderItem findItem(RepairOrder order, Long itemId) {
        return order.getItems().stream().filter(i -> i.getId().equals(itemId)).findFirst()
                .orElseThrow(NotFoundException::new);
    }

    // ---------- Ödəniş və şəkil ----------

    public void pay(CurrentUser user, Long orderId, BigDecimal amount) {
        RepairOrder order = lock(user, orderId);
        order.pay(amount);
        order.log(user.signature(), "Ödəniş qeyd edildi: " + Money.format(amount), false);
    }

    public void addPhoto(CurrentUser user, Long orderId, byte[] image, String caption) {
        RepairOrder order = lock(user, orderId);
        String fileName = photoStorage.save(image);
        try {
            order.addPhoto(fileName, caption);
        } catch (RuleException e) {
            photoStorage.delete(fileName);
            throw e;
        }
        order.log(user.signature(), "Şəkil əlavə edildi", true);
    }
}
