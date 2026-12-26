package az.avtoservis.model;

import java.util.Set;

/** Xəritədə göstərilə bilən yer. Workshop CRM-dən istifadə edir, PublicPlace isə yalnız açıq xəritədən götürülüb. */
public interface MapPlace {
    String getName();

    String getAddress();

    /** Məlum deyilsə null. */
    String getPhone();

    Location getLocation();

    /** Məlum deyilsə boşdur. */
    Set<String> getBrands();

    /** Məlumatın mənbəyi. Servis özü qeydiyyatdan keçibsə null. */
    default String getSource() { return null; }

    default boolean supportsBrand(String brand) {
        return getBrands().stream().anyMatch(b -> b.equalsIgnoreCase(brand));
    }
}
