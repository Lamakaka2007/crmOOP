package az.avtoservis.model;

import jakarta.persistence.*;

@Entity
@DiscriminatorValue("MECHANIC")
public class Mechanic extends Employee {
    private String specialty; // yalnız ustaya aid: ixtisas

    protected Mechanic() {
    }

    public Mechanic(Workshop workshop, String name, String phone, String username, String passwordHash,
                    String specialty) {
        super(workshop, name, phone, username, passwordHash);
        this.specialty = Text.optional(specialty, "İxtisas");
    }

    public String getSpecialty() { return specialty; }

    @Override
    public String getRole() { return "Usta"; }

    @Override
    public String getAuthority() { return "ROLE_MECHANIC"; }
}
