package az.avtoservis.model;

import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;

/**
 * Təmir sifarişi: layihənin əsas class-ı.
 * Status kənardan dəyişdirilmir, yalnız buradakı metodlarla (encapsulation):
 * NEW → ASSIGNED → IN_PROGRESS → READY → COMPLETED.
 */
@Entity
public class RepairOrder {
    private static final SecureRandom RANDOM = new SecureRandom();

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private Workshop workshop;
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private Car car;
    @ManyToOne(fetch = FetchType.LAZY)
    private Mechanic mechanic;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(nullable = false)
    private OrderStatus status = OrderStatus.NEW;

    private String complaint;

    /** Müştəri linkinin gizli hissəsi. Təsadüfidir, təxmin etmək olmur. */
    @Column(nullable = false, unique = true)
    private String trackingToken;

    @Column(nullable = false)
    private LocalDateTime createdAt;
    private LocalDateTime completedAt;

    @OneToMany(mappedBy = "repairOrder", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id")
    private List<OrderItem> items = new ArrayList<>();
    @OneToMany(mappedBy = "repairOrder", cascade = CascadeType.ALL)
    @OrderBy("id")
    private List<Payment> payments = new ArrayList<>();
    @OneToMany(mappedBy = "repairOrder", cascade = CascadeType.ALL)
    @OrderBy("id")
    private List<OrderPhoto> photos = new ArrayList<>();
    @OneToMany(mappedBy = "repairOrder", cascade = CascadeType.ALL)
    @OrderBy("id")
    private List<OrderEvent> events = new ArrayList<>();

    protected RepairOrder() {
    }

    public RepairOrder(Car car, String complaint) {
        this(car, complaint, LocalDateTime.now());
    }

    public RepairOrder(Car car, String complaint, LocalDateTime createdAt) {
        this.createdAt = createdAt;
        this.workshop = car.getWorkshop();
        this.car = car;
        this.complaint = Text.optional(complaint, "Şikayət");
        byte[] bytes = new byte[24];
        RANDOM.nextBytes(bytes);
        this.trackingToken = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        car.addOrder(this);
    }

    // ---------- Status ----------

    public void assign(Mechanic newMechanic) {
        require(OrderStatus.NEW, OrderStatus.ASSIGNED);
        mechanic = newMechanic;
        status = OrderStatus.ASSIGNED;
    }

    public void start() {
        require(OrderStatus.ASSIGNED); // usta olmadan təmir başlamır
        status = OrderStatus.IN_PROGRESS;
    }

    public void markReady() {
        require(OrderStatus.IN_PROGRESS);
        if (hasPendingItems()) {
            throw new RuleException("Müştərinin cavab vermədiyi iş var");
        }
        if (items.stream().noneMatch(OrderItem::isApproved)) {
            throw new RuleException("Sifarişdə təsdiqlənmiş iş yoxdur");
        }
        status = OrderStatus.READY;
    }

    public void complete() {
        complete(LocalDateTime.now());
    }

    /** Maşın təhvil verilir. Borc qala bilər: o, borc siyahısında görünəcək. */
    public void complete(LocalDateTime when) {
        require(OrderStatus.READY);
        status = OrderStatus.COMPLETED;
        completedAt = when;
    }

    public void cancel() {
        if (status.isClosed()) {
            throw new RuleException("Sifariş artıq bağlanıb");
        }
        if (getPaid().signum() > 0) {
            throw new RuleException("Ödəniş qeyd olunmuş sifarişi ləğv etmək olmaz");
        }
        items.forEach(OrderItem::release); // hissələr anbara qayıdır
        status = OrderStatus.CANCELLED;
    }

    private void require(OrderStatus... allowed) {
        if (!List.of(allowed).contains(status)) {
            throw new RuleException("Bu əməliyyat hazırda mümkün deyil. Status: " + status.getLabel());
        }
    }

    // ---------- İşlər və hissələr ----------

    /** Müştərinin təsdiqini gözləyən iş əlavə edir. */
    public void propose(OrderItem item) {
        require(OrderStatus.NEW, OrderStatus.ASSIGNED, OrderStatus.IN_PROGRESS);
        item.attachTo(this);
        items.add(item);
    }

    /** Müştəri ilə yerində razılaşdırılmış iş: dərhal hesaba yazılır. */
    public void addAgreed(OrderItem item) {
        propose(item);
        item.approve();
    }

    public void approve(OrderItem item) {
        requireOpenFor(item);
        item.approve();
    }

    public void reject(OrderItem item) {
        requireOpenFor(item);
        item.reject();
    }

    public void remove(OrderItem item) {
        requireOpenFor(item);
        BigDecimal newTotal = item.isApproved() ? getTotal().subtract(item.getPrice()) : getTotal();
        if (newTotal.compareTo(getPaid()) < 0) {
            throw new RuleException("Bu işi silmək olmaz: müştəri artıq daha çox ödəyib");
        }
        item.release();
        items.remove(item);
    }

    private void requireOpenFor(OrderItem item) {
        require(OrderStatus.NEW, OrderStatus.ASSIGNED, OrderStatus.IN_PROGRESS);
        if (!items.contains(item)) {
            throw new RuleException("Bu iş həmin sifarişə aid deyil");
        }
    }

    public boolean hasPendingItems() { return items.stream().anyMatch(OrderItem::isPending); }

    // ---------- Pul ----------

    public BigDecimal getTotal() {
        BigDecimal total = BigDecimal.ZERO;
        for (OrderItem item : items) {
            if (item.isApproved()) {
                total = total.add(item.getPrice()); // polymorphism burada işləyir
            }
        }
        return total;
    }

    public BigDecimal getPaid() {
        return payments.stream().map(Payment::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public BigDecimal getDebt() { return getTotal().subtract(getPaid()); }

    public void pay(BigDecimal amount) {
        pay(amount, LocalDateTime.now());
    }

    /** Overloading: eyni adlı metod, fərqli parametrlər. */
    public void pay(BigDecimal amount, LocalDateTime when) {
        if (status == OrderStatus.CANCELLED) {
            throw new RuleException("Ləğv edilmiş sifarişə ödəniş yazılmır");
        }
        Payment payment = new Payment(this, amount, when);
        if (payment.getAmount().compareTo(getDebt()) > 0) {
            throw new RuleException("Məbləğ borcdan çoxdur. Qalıq borc: " + Money.format(getDebt()));
        }
        payments.add(payment);
    }

    // ---------- Şəkil və tarixçə ----------

    public void addPhoto(String fileName, String caption) {
        require(OrderStatus.ASSIGNED, OrderStatus.IN_PROGRESS, OrderStatus.READY);
        if (photos.size() >= 20) {
            throw new RuleException("Bir sifarişə ən çox 20 şəkil əlavə olunur");
        }
        photos.add(new OrderPhoto(this, fileName, caption));
    }

    public void log(String actor, String text, boolean customerVisible) {
        events.add(new OrderEvent(this, actor, text, customerVisible));
    }

    /** Səhifə bu mətn dəyişəndə yenilənir. */
    public String getVersionTag() { return status + "-" + events.size(); }

    public Long getId() { return id; }
    public Workshop getWorkshop() { return workshop; }
    public Car getCar() { return car; }
    public Mechanic getMechanic() { return mechanic; }
    public OrderStatus getStatus() { return status; }
    public String getComplaint() { return complaint; }
    public String getTrackingToken() { return trackingToken; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getCompletedAt() { return completedAt; }
    public List<OrderItem> getItems() { return List.copyOf(items); }
    public List<Payment> getPayments() { return List.copyOf(payments); }
    public List<OrderPhoto> getPhotos() { return List.copyOf(photos); }
    public List<OrderEvent> getEvents() { return List.copyOf(events); }
}
