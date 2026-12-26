package az.avtoservis.model;

import jakarta.persistence.*;

@Entity
@DiscriminatorValue("OWNER")
public class Owner extends Employee {
    protected Owner() {
    }

    public Owner(Workshop workshop, String name, String phone, String username, String passwordHash) {
        super(workshop, name, phone, username, passwordHash);
    }

    @Override
    public String getRole() { return "Sahibkar"; }

    @Override
    public String getAuthority() { return "ROLE_OWNER"; }
}
