package az.avtoservis.model;

import jakarta.persistence.*;

@Entity
@DiscriminatorValue("ADMIN")
public class Admin extends Employee {
    protected Admin() {
    }

    public Admin(Workshop workshop, String name, String phone, String username, String passwordHash) {
        super(workshop, name, phone, username, passwordHash);
    }

    @Override
    public String getRole() { return "Administrator"; }

    @Override
    public String getAuthority() { return "ROLE_ADMIN"; }
}
