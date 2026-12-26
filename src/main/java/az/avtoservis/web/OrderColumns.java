package az.avtoservis.web;

import az.avtoservis.model.OrderStatus;
import az.avtoservis.model.RepairOrder;
import org.springframework.stereotype.Component;

import java.util.List;

/** İş lövhəsində sifarişləri statusa görə sütunlara ayırır. */
@Component("orderColumns")
public class OrderColumns {
    public List<RepairOrder> in(List<RepairOrder> orders, OrderStatus status) {
        return orders.stream().filter(o -> o.getStatus() == status).toList();
    }

    public int count(List<RepairOrder> orders, OrderStatus status) {
        return in(orders, status).size();
    }
}
