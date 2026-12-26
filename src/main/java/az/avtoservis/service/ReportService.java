package az.avtoservis.service;

import az.avtoservis.model.*;
import az.avtoservis.repository.PartRepository;
import az.avtoservis.repository.RepairOrderRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

/** Sahibkar üçün hesabat. İcarə, maaş və vergi bura daxil deyil. */
@Service
@Transactional(readOnly = true)
public class ReportService {
    public record Day(LocalDate date, BigDecimal amount) {
    }

    public record Report(BigDecimal income, BigDecimal partsMargin, long completed, BigDecimal totalDebt,
                         BigDecimal maxDay, List<Day> days, List<Part> lowParts) {
    }

    private final RepairOrderRepository orders;
    private final PartRepository parts;

    public ReportService(RepairOrderRepository orders, PartRepository parts) {
        this.orders = orders;
        this.parts = parts;
    }

    public Report build(CurrentUser user, int dayCount) {
        LocalDate today = LocalDate.now();
        LocalDate first = today.minusDays(dayCount - 1L);
        LocalDateTime from = first.atStartOfDay();
        LocalDateTime to = today.plusDays(1).atStartOfDay();
        Long workshopId = user.workshopId();

        Map<LocalDate, BigDecimal> byDay = new TreeMap<>();
        first.datesUntil(today.plusDays(1)).forEach(d -> byDay.put(d, BigDecimal.ZERO)); // boş günlər də görünür
        for (Payment p : orders.findPayments(workshopId, from, to)) {
            byDay.merge(p.getPaidAt().toLocalDate(), p.getAmount(), BigDecimal::add);
        }
        List<Day> days = byDay.entrySet().stream().map(e -> new Day(e.getKey(), e.getValue())).toList();

        return new Report(
                sum(days.stream().map(Day::amount).toList()),
                sum(orders.findSoldParts(workshopId, from, to).stream().map(PartItem::getMargin).toList()),
                orders.countByWorkshopIdAndStatusAndCompletedAtBetween(workshopId, OrderStatus.COMPLETED, from, to),
                sum(debtors(user).stream().map(RepairOrder::getDebt).toList()),
                days.stream().map(Day::amount).max(Comparator.naturalOrder()).orElse(BigDecimal.ZERO),
                days,
                parts.findByWorkshopIdOrderByName(workshopId).stream().filter(Part::isLow).toList());
    }

    /** Maşını hazır olan və ya təhvil verilən, amma tam ödəməyənlər. Böyük borc əvvəl gəlir. */
    public List<RepairOrder> debtors(CurrentUser user) {
        return orders.findByWorkshopIdAndStatusInOrderByIdDesc(user.workshopId(),
                        Set.of(OrderStatus.READY, OrderStatus.COMPLETED)).stream()
                .filter(o -> o.getDebt().signum() > 0)
                .sorted(Comparator.comparing(RepairOrder::getDebt).reversed())
                .toList();
    }

    public static BigDecimal sum(Collection<BigDecimal> values) {
        return values.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
