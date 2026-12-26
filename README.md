# Avtoservis CRM

Müştəri təmiri telefonunda izləyir və hər əlavə işi özü təsdiqləyir. Servis sifarişi, anbarı və borcları bir yerdə saxlayır.

## Başlamaq

JDK 25 lazımdır. Aşağıdakı fayllardan birini iki dəfə klikləyin, sonra http://localhost:8080 açın.

| Fayl | Nə üçün | Baza |
|---|---|---|
| `start.bat` | Demo, uydurma məlumatla | `data/demo` |
| `start-pilot.bat` | Real servisdə sınaq, boş baza | `data/pilot` |
| `start-postgres.bat` | PostgreSQL ilə. Əvvəl `docker compose up -d` | PostgreSQL |

Demo hesabları: `sahib`, `admin`, `usta`, `usta2`. Şifrə: `demo1234`. Pilotda əvvəlcə servisi qeydiyyatdan keçirin.

Demonu sıfırlamaq üçün proqramı dayandırın və `data/demo` qovluğunu silin.

## 3D zal

Toyota Camry XV40 və BMW M5 F10 tam 360° fırlanır: http://localhost:8080/showroom/camry-xv40 və http://localhost:8080/showroom/bmw-f10. Camry-nin salonuna da baxmaq olar. Bu iki maşının fotosunda "3D 360°" düyməsi var.

## Telefonla açmaq

1. Noutbuk və telefon eyni Wi-Fi-da olsun.
2. Windows soruşsa, Java üçün şəxsi şəbəkəyə (Private) icazə verin.
3. Sifariş səhifəsindəki QR kodu telefonla oxudun. İşçi üçün ünvan QR-dakı ilə eynidir, sadəcə `/t/...` hissəsi olmadan.

Açılmırsa, telefonun hotspot-una keçin: bəzi ictimai şəbəkələr cihazları bir-birindən ayırır.

## Pilot zamanı

- Hər axşam proqramı dayandırın və `data/pilot` qovluğunun surətini çıxarın. Baza və şəkillər oradadır.
- Bu qovluqda real müştəri məlumatı olur. Onu GitHub-a və çata göndərməyin.

## Testlər

```powershell
.\mvnw.cmd test
```

`JAVA_HOME` JDK 25-i göstərməlidir. Kodu dəyişəndən sonra `.\mvnw.cmd package` ilə yenidən yığın, `start.bat` köhnə yığını işə salır.

## Hələ olmayanlar

- Real SMS və bank ödənişi yoxdur. WhatsApp mesajını işçi özü göndərir.
- Müştəri linki yalnız eyni Wi-Fi-da açılır. İnternetdə işləmək üçün server və HTTPS lazımdır.
- Xəritənin şəkli internet istəyir. Telefonda yeri avtomatik təyin etmək HTTPS olmadan işləmir, rayonu seçin.
- Neftçaladakı üç yer OpenStreetMap-dandır (24.12.2026, ODbL), telefonları orada yazılmayıb.
- Maşın fotoları nümunədir, müştərinin öz maşını deyil. Hamısı: Maşınlar → Fotolar və 3D.

## Sənədlər

- [docs/komanda.html](docs/komanda.html): 5 nəfər üçün bölgü
- [docs/mudafie.md](docs/mudafie.md): demo ssenarisi və suallar
- [docs/uml.svg](docs/uml.svg): class diaqramı
- [docs/menbeler.md](docs/menbeler.md): fotoların və 3D modellərin müəllifləri, lisenziyalar
