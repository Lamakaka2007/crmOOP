package az.avtoservis.model;

import java.util.List;
import java.util.Set;

/**
 * Açıq xəritədən götürülmüş real servis. CRM müştərisi deyil, ona görə bazada saxlanmır.
 * Mənbə: OpenStreetMap, ODbL, 24.12.2026. Telefon və markalar orada yazılmayıb.
 */
public class PublicPlace implements MapPlace {
    /** Mötərizədəki rəqəm OpenStreetMap nömrəsidir: openstreetmap.org/node/... */
    public static final List<PublicPlace> ALL = List.of(
            new PublicPlace("Avtoservis", "Neftçala, Heydər Əliyev pr.", 39.3967342, 49.2349197), // 14457433611
            new PublicPlace("Avtoservis", "Neftçala, şəhərin cənubu", 39.3670194, 49.2433016),    // 14427577855
            new PublicPlace("Təkər təmiri", "Neftçala, Heydər Əliyev pr.", 39.3963072, 49.2418250)); // 14457433605

    private final String name;
    private final String address;
    private final Location location;

    public PublicPlace(String name, String address, double latitude, double longitude) {
        this.name = name;
        this.address = address;
        this.location = new Location(latitude, longitude);
    }

    @Override
    public String getName() { return name; }

    @Override
    public String getAddress() { return address; }

    @Override
    public String getPhone() { return null; }

    @Override
    public Location getLocation() { return location; }

    @Override
    public Set<String> getBrands() { return Set.of(); }

    @Override
    public String getSource() { return "OpenStreetMap"; }
}
