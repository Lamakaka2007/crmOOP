package az.avtoservis.model;

import jakarta.persistence.*;

/** Sistemə girişi olan işçi. */
@Entity
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "position")
public abstract class Employee extends Person {
    @Column(nullable = false, unique = true)
    private String username;

    @Column(nullable = false)
    private String passwordHash; // açıq şifrə heç vaxt saxlanmır

    protected Employee() {
    }

    protected Employee(Workshop workshop, String name, String phone, String username, String passwordHash) {
        super(workshop, name, phone);
        this.username = username;
        this.passwordHash = passwordHash;
    }

    /** Spring Security üçün icazə adı. */
    public abstract String getAuthority();

    public String getUsername() { return username; }
    public String getPasswordHash() { return passwordHash; }
}
