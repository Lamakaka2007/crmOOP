package az.avtoservis.model;

import jakarta.persistence.*;

/** İnsanların ortaq bazası. abstract: "sadəcə insan" obyekti yaradılmır. */
@MappedSuperclass
public abstract class Person {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String phone;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private Workshop workshop;

    protected Person() {
    }

    protected Person(Workshop workshop, String name, String phone) {
        this.workshop = workshop;
        this.name = Text.required(name, "Ad");
        this.phone = PhoneNumber.normalize(phone);
    }

    /** Hər varis öz rolunu özü yazır. */
    public abstract String getRole();

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getPhone() { return phone; }
    public Workshop getWorkshop() { return workshop; }
}
