# Avtoservis CRM

Müştəri təmiri telefonunda izləyir və hər əlavə işi özü təsdiqləyir. Servis sifarişi, anbarı və borcları bir yerdə saxlayır.

## Komanda: kim nəyi yükləyir

**Hamı eyni şeyi, bütün layihəni yükləyir.** Bir faylı ayrıca yükləmək olmaz: o, layihənin digər class-larından istifadə edir və tək işləmir.

1. [Layihəni ZIP kimi yükləyin](https://github.com/Lamakaka2007/crmOOP/archive/refs/heads/main.zip) və qovluğa açın.
2. Qovluğu IntelliJ IDEA-da açın, JDK 25 seçin. İlk dəfə internet lazımdır, kitabxanalar yüklənir.
3. Cədvəldən öz faylınızı açın və `main` yanındakı yaşıl üçbucağı basın.
4. `docs/komanda.html` faylını brauzerdə açın: orada mətniniz, kodunuz və suallar var.

| Kim | Mövzu | Öz faylı | Oxumalı olduğu class-lar |
|---|---|---|---|
| Hüseyn (lider) | Encapsulation | [Huseyn.java](src/main/java/az/avtoservis/komanda/Huseyn.java) | [RepairOrder](src/main/java/az/avtoservis/model/RepairOrder.java), [OrderStatus](src/main/java/az/avtoservis/model/OrderStatus.java), [Payment](src/main/java/az/avtoservis/model/Payment.java) |
| Kamran | Inheritance | [Kamran.java](src/main/java/az/avtoservis/komanda/Kamran.java) | [Employee](src/main/java/az/avtoservis/model/Employee.java), [Owner](src/main/java/az/avtoservis/model/Owner.java), [Admin](src/main/java/az/avtoservis/model/Admin.java), [Mechanic](src/main/java/az/avtoservis/model/Mechanic.java) |
| Ləman | Polymorphism | [Leman.java](src/main/java/az/avtoservis/komanda/Leman.java) | [OrderItem](src/main/java/az/avtoservis/model/OrderItem.java), [ServiceItem](src/main/java/az/avtoservis/model/ServiceItem.java), [PartItem](src/main/java/az/avtoservis/model/PartItem.java), [Part](src/main/java/az/avtoservis/model/Part.java) |
| Merva | Abstraction | [Merva.java](src/main/java/az/avtoservis/komanda/Merva.java) | [Person](src/main/java/az/avtoservis/model/Person.java), [Customer](src/main/java/az/avtoservis/model/Customer.java), [Car](src/main/java/az/avtoservis/model/Car.java) |
| Könül | Interface | [Konul.java](src/main/java/az/avtoservis/komanda/Konul.java) | [NotificationSender](src/main/java/az/avtoservis/service/NotificationSender.java), [WhatsAppLinkSender](src/main/java/az/avtoservis/service/WhatsAppLinkSender.java), [SmsSender](src/main/java/az/avtoservis/service/SmsSender.java) |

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

- [docs/komanda.html](docs/komanda.html): kim hansı OOP mövzusunu izah edir. Hər kəsin faylı `src/main/java/az/avtoservis/komanda` qovluğundadır
- [docs/mudafie.md](docs/mudafie.md): demo ssenarisi və suallar
- [docs/uml.svg](docs/uml.svg): class diaqramı
- [docs/menbeler.md](docs/menbeler.md): fotoların və 3D modellərin müəllifləri, lisenziyalar



[![Architecture diagram of lamakaka2007/crmoop](https://gitdiagram.com/lamakaka2007/crmoop/diagram.png)](https://gitdiagram.com/lamakaka2007/crmoop?utm_source=readme&utm_medium=picture)
