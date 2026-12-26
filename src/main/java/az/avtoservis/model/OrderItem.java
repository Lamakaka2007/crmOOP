package az.avtoservis.model;

import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;

/** Hesabdakı bir sətir. Müştəri təsdiqləməyincə cəmə daxil olmur. */
@Entity
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "kind")
public abstract class OrderItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private RepairOrder repairOrder;

    @Column(nullable = false)
    private String name;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(nullable = false)
    private ApprovalStatus approval = ApprovalStatus.PENDING;

    protected OrderItem() {
    }

    protected OrderItem(String name) {
        this.name = Text.required(name, "İşin adı");
    }

    /** Polymorphism: hər növ qiymətini özü hesablayır. */
    public abstract BigDecimal getPrice();

    /** Müştəri razı olanda nə baş verir? Xidmətdə heç nə, hissədə anbar azalır. */
    protected void onApproved() {
    }

    /** Hissədirsə, yanında şəkli göstərilir. */
    public boolean isFromStock() { return false; }

    /** Təsdiqlənmiş sətir silinəndə nə baş verir? Hissə anbara qayıdır. */
    protected void onReleased() {
    }

    void attachTo(RepairOrder order) { this.repairOrder = order; }

    void approve() {
        requirePending();
        onApproved(); // anbarda yoxdursa burada xəta çıxır və status dəyişmir
        approval = ApprovalStatus.APPROVED;
    }

    void reject() {
        requirePending();
        approval = ApprovalStatus.REJECTED;
    }

    void release() {
        if (isApproved()) {
            onReleased();
        }
    }

    private void requirePending() {
        if (!isPending()) {
            throw new RuleException("Bu işə artıq cavab verilib");
        }
    }

    public boolean isPending() { return approval == ApprovalStatus.PENDING; }
    public boolean isApproved() { return approval == ApprovalStatus.APPROVED; }

    public Long getId() { return id; }
    public String getName() { return name; }
    public ApprovalStatus getApproval() { return approval; }
    public RepairOrder getRepairOrder() { return repairOrder; }
}
