package az.avtoservis.service;

import az.avtoservis.model.Money;
import az.avtoservis.model.OrderItem;
import az.avtoservis.model.RepairOrder;
import az.avtoservis.repository.RepairOrderRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Müştərinin link ilə etdiyi işlər: baxmaq, təsdiqləmək, imtina etmək. */
@Service
@Transactional
public class TrackingService {
    private static final String CUSTOMER = "Müştəri (link ilə)";

    private final RepairOrderRepository orders;

    public TrackingService(RepairOrderRepository orders) {
        this.orders = orders;
    }

    @Transactional(readOnly = true)
    public RepairOrder get(String token) {
        return orders.findByTrackingToken(token).orElseThrow(NotFoundException::new);
    }

    public void answer(String token, Long itemId, boolean approved) {
        RepairOrder order = orders.lockByTrackingToken(token).orElseThrow(NotFoundException::new);
        OrderItem item = OrderService.findItem(order, itemId);
        String line = item.getName() + ", " + Money.format(item.getPrice());
        if (approved) {
            order.approve(item);
            order.log(CUSTOMER, "Təsdiq etdi: " + line, true);
        } else {
            order.reject(item);
            order.log(CUSTOMER, "İmtina etdi: " + line, true);
        }
    }
}
