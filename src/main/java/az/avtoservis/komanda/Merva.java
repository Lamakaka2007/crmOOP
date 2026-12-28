package az.avtoservis.komanda;

import az.avtoservis.model.*;

import java.lang.reflect.Modifier;
import java.util.List;

/**
 * Merva: ABSTRACTION (abstract class).
 * Person ümumi anlayışdır: "sadəcə insan" yaradılmır, yalnız konkret müştəri və ya işçi.
 */
public class Merva {
    public static void main(String[] args) {
        Workshop workshop = new Workshop("Demo Servis", "Bakı", "012-000-00-00", new Location(40.41, 49.87), List.of("Lexus"));

        // Person person = new Person(workshop, "Səbinə", "055-000-00-13");   // yazmaq olmur: Person abstract-dır
        System.out.println("1) Hansı class abstract-dır:");
        System.out.println("   Person:   " + Modifier.isAbstract(Person.class.getModifiers()));
        System.out.println("   Customer: " + Modifier.isAbstract(Customer.class.getModifiers()));

        System.out.println("\n2) Konkret insanlar:");
        Customer customer = new Customer(workshop, "Səbinə", "0550000013");
        Mechanic mechanic = new Mechanic(workshop, "Samir", "055-000-00-04", "usta2", "hash", "Elektrik");
        introduce(customer);
        introduce(mechanic);
    }

    /** Bu metod yalnız Person-u tanıyır. Kimin gəldiyini bilməsi lazım deyil. */
    private static void introduce(Person person) {
        System.out.println("   " + person.getRole() + ": " + person.getName() + ", " + person.getPhone());
    }
}
