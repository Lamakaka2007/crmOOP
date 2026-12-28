package az.avtoservis.komanda;

import az.avtoservis.model.*;

import java.util.List;

/**
 * Kamran: INHERITANCE.
 * Person -> Employee -> Mechanic. Ortaq kod bir dəfə yazılıb, varis onu hazır alır.
 */
public class Kamran {
    public static void main(String[] args) {
        Workshop workshop = new Workshop("Demo Servis", "Bakı", "012-000-00-00", new Location(40.41, 49.87), List.of("BMW"));
        Mechanic mechanic = new Mechanic(workshop, "Rauf", "055-000-00-03", "usta", "hash", "Mühərrik");

        System.out.println("1) Mechanic nəyi haradan alır:");
        System.out.println("   Person   -> ad:      " + mechanic.getName());
        System.out.println("   Person   -> telefon: " + mechanic.getPhone());
        System.out.println("   Employee -> login:   " + mechanic.getUsername());
        System.out.println("   Mechanic -> ixtisas: " + mechanic.getSpecialty());

        System.out.println("\n2) Miras zənciri:");
        for (Class<?> c = mechanic.getClass(); c != Object.class; c = c.getSuperclass()) {
            System.out.println("   " + c.getSimpleName());
        }

        System.out.println("\n3) Üç vəzifə, hamısı Employee-nin varisidir:");
        Owner owner = new Owner(workshop, "Kənan", "050-000-00-01", "sahib", "hash");
        Admin admin = new Admin(workshop, "Aysel", "050-000-00-02", "admin", "hash");
        for (Employee e : List.of(owner, admin, mechanic)) {
            System.out.println("   " + e.getName() + ": " + e.getRole() + ", icazə " + e.getAuthority());
        }
    }
}
