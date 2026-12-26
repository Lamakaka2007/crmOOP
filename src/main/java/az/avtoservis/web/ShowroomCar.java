package az.avtoservis.web;

import java.util.List;

/** 3D zaldakı maşın və modelin müəllifi. Modellər CC BY 4.0 lisenziyası ilə paylaşılıb, müəllif göstərilməlidir. */
public record ShowroomCar(String key, String title, String work, String author, String source, String changes) {

    public static final List<ShowroomCar> ALL = List.of(
            new ShowroomCar("camry-xv40", "Toyota Camry XV40", "улучшеная модель 2007 toyota-camry",
                    "tnikita (orada ilkin müəllif kimi 3dModelsDiscontinued göstərilib)",
                    "https://sketchfab.com/3d-models/2007-toyota-camry-32fbfc7624074f1ca8cdb59f4b3b5ee3",
                    "yüngülləşdirilib, materiallar və işıqlar yenidən qurulub, nömrə əlavə edilib"),
            new ShowroomCar("bmw-f10", "BMW M5 F10", "BMW M5 2012", "Blueky",
                    "https://sketchfab.com/3d-models/bmw-m5-2012-b767bf3e6faf46d6b4919254996cb163",
                    "yüngülləşdirilib, materiallar, fara və disklər yenidən qurulub"));
}
