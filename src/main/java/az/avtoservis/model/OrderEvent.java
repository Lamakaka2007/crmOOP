package az.avtoservis.model;

import jakarta.persistence.*;

import java.time.LocalDateTime;

/** Sifarişin tarixçəsində bir sətir: kim, nə vaxt, nə etdi. Dəyişdirilmir və silinmir. */
@Entity
public class OrderEvent {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private RepairOrder repairOrder;

    @Column(nullable = false)
    private String actor;
    @Column(nullable = false, length = 500)
    private String text;
    /** Ödəniş kimi yalnız servisin gördüyü qeydlər üçün false. */
    private boolean customerVisible;
    @Column(nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    protected OrderEvent() {
    }

    OrderEvent(RepairOrder repairOrder, String actor, String text, boolean customerVisible) {
        this.repairOrder = repairOrder;
        this.actor = actor;
        this.text = text;
        this.customerVisible = customerVisible;
    }

    public Long getId() { return id; }
    public String getActor() { return actor; }
    public String getText() { return text; }
    public boolean isCustomerVisible() { return customerVisible; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
