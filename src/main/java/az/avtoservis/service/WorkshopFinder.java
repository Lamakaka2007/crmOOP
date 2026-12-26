package az.avtoservis.service;

import az.avtoservis.model.Location;
import az.avtoservis.model.MapPlace;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;

/** Yaxın servisləri tapır: əvvəl marka, sonra məsafə, yaxından uzağa. */
@Component
public class WorkshopFinder {
    public List<MapPlace> findNearest(List<? extends MapPlace> all, Location from, String brand, double maxKm) {
        return all.stream()
                .filter(p -> brand == null || brand.isBlank() || p.supportsBrand(brand))
                .filter(p -> p.getLocation().distanceKm(from) <= maxKm)
                .sorted(Comparator.comparingDouble(p -> p.getLocation().distanceKm(from)))
                .<MapPlace>map(p -> p)
                .toList();
    }
}
