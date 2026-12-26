package az.avtoservis.repository;

import az.avtoservis.model.OrderStatus;
import az.avtoservis.model.Payment;
import az.avtoservis.model.PartItem;
import az.avtoservis.model.RepairOrder;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Limit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

/** Hər sorğuda workshopId var: bir servis digərinin sifarişini görə bilməz. */
public interface RepairOrderRepository extends JpaRepository<RepairOrder, Long> {
    Optional<RepairOrder> findByIdAndWorkshopId(Long id, Long workshopId);

    Optional<RepairOrder> findByTrackingToken(String trackingToken);

    /** Dəyişiklikdən əvvəl sifarişi kilidləyir: iki eyni vaxtlı sorğu növbə ilə işləyir. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select o from RepairOrder o where o.id = :id and o.workshop.id = :workshopId")
    Optional<RepairOrder> lockByIdAndWorkshopId(Long id, Long workshopId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select o from RepairOrder o where o.trackingToken = :token")
    Optional<RepairOrder> lockByTrackingToken(String token);

    List<RepairOrder> findByWorkshopIdAndStatusInOrderByIdDesc(Long workshopId, Collection<OrderStatus> statuses);

    List<RepairOrder> findByWorkshopIdAndStatusInOrderByIdDesc(Long workshopId, Collection<OrderStatus> statuses,
                                                               Limit limit);

    @Query("""
            select p from Payment p
            where p.repairOrder.workshop.id = :workshopId and p.paidAt >= :from and p.paidAt < :to""")
    List<Payment> findPayments(Long workshopId, LocalDateTime from, LocalDateTime to);

    @Query("""
            select i from PartItem i
            where i.repairOrder.workshop.id = :workshopId
              and i.approval = az.avtoservis.model.ApprovalStatus.APPROVED
              and i.repairOrder.status = az.avtoservis.model.OrderStatus.COMPLETED
              and i.repairOrder.completedAt >= :from and i.repairOrder.completedAt < :to""")
    List<PartItem> findSoldParts(Long workshopId, LocalDateTime from, LocalDateTime to);

    long countByWorkshopIdAndStatusAndCompletedAtBetween(Long workshopId, OrderStatus status,
                                                         LocalDateTime from, LocalDateTime to);
}
