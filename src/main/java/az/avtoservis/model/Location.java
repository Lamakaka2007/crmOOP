package az.avtoservis.model;

import jakarta.persistence.Embeddable;

/** Xəritədə bir nöqtə. */
@Embeddable
public class Location {
    private static final double EARTH_RADIUS_KM = 6371;

    private double latitude;
    private double longitude;

    protected Location() { // JPA üçün
    }

    public Location(double latitude, double longitude) {
        if (!(Math.abs(latitude) <= 90) || !(Math.abs(longitude) <= 180)) {
            throw new RuleException("Koordinat yanlışdır");
        }
        this.latitude = latitude;
        this.longitude = longitude;
    }

    /** Düz xətt üzrə məsafə (haversine düsturu). Yol məsafəsi bundan uzun ola bilər. */
    public double distanceKm(Location other) {
        double dLat = Math.toRadians(other.latitude - latitude);
        double dLon = Math.toRadians(other.longitude - longitude);
        double a = Math.pow(Math.sin(dLat / 2), 2)
                + Math.cos(Math.toRadians(latitude))
                * Math.cos(Math.toRadians(other.latitude))
                * Math.pow(Math.sin(dLon / 2), 2);
        return EARTH_RADIUS_KM * 2 * Math.asin(Math.sqrt(a));
    }

    public double getLatitude() { return latitude; }
    public double getLongitude() { return longitude; }
}
