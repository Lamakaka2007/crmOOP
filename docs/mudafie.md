# Müdafiə: demo ssenarisi və münsiflərin sualları

Kimin hansı kodu izah etdiyi: [komanda.html](komanda.html). Class diaqramı: [uml.svg](uml.svg).

## Bir cümlə ilə layihə

Müştəri maşınının təmirini öz telefonunda görür və hər əlavə işə özü razılıq verir, servis isə sifarişi, anbarı və borcları bir yerdə saxlayır.

## Demo, 3 dəqiqə

Hazırlıq: `data/demo` qovluğunu silin ki, baza təzə olsun, sonra `start.bat` açın. Noutbuk və telefon eyni Wi-Fi-da olmalıdır. Noutbukda `admin`, ikinci telefonda `usta` kimi daxil olun. Şifrə hər ikisində `demo1234`.

| Vaxt | Kim | Nə edir | Nə deyir |
|---|---|---|---|
| 0:00 | Admin | `10-AA-001` yazır, tarixçəni açır | "Nömrəni yazdıq, əvvəlki təmir göründü. Dəftər vərəqləmirik" |
| 0:25 | Admin | Sifariş açır, usta Raufu seçir, "Yağın dəyişdirilməsi, 30 AZN" yazır (yerində razılaşdırılıb) | "Qiymət əvvəlcədən məlumdur" |
| 0:55 | Müştəri | QR kodu telefonla açır | "Quraşdırma və şifrə yoxdur" |
| 1:10 | Usta | Telefonda təmirə başlayır, şəkil çəkir, "Əyləc bəndi, 60 AZN" təklif edir | "Usta problemi şəkillə göstərir" |
| 1:40 | Müştəri | "Təsdiq edirəm" basır | "İndi cəm 90 AZN oldu və hissə anbardan çıxdı. Razılıq olmasaydı, heç nə dəyişməzdi" |
| 2:05 | Admin | "Hazırdır", 50 AZN ödəniş, təhvil | "Qalan 40 AZN borc itmir" |
| 2:30 | Sahibkar | Borclar və Hesabat | "Kim borcludur, nə qədər gəlir var, hansı hissə bitir" |
| 2:50 | Sürücü | Xəritə, marka seçimi | "Yeni müştəri servisi belə tapır" |

Ehtiyat plan: eyni ssenarini əvvəlcədən ekran videosuna yazın. Zalın Wi-Fi-ı telefonu noutbuka buraxmaya bilər, ona görə telefonun öz hotspot-unu da yoxlayın.

## Çəkiliş üçün qaydalar

- Əvvəl 3-7 gün real sınaq edin (`start-pilot.bat`, baza boşdur). Slayda yalnız həqiqətən alınan rəqəmləri yazın, kiçik olsa da.
- Oynanılmış səhnəyə "Demo ssenari" yazın. Münsif sahibkara zəng edib soruşa bilər.
- Müştəridən razılıq alın, nömrə nişanını və telefonu videoda gizlədin.
- Sahibkardan tənqid də soruşun: "Nə çatışmır?" sualına real cavab tərifdən inandırıcıdır.

## Münsiflərin sualları

**Azərbaycanda belə sistem artıq var?**
Var. EAVTO.AZ və Systeam servis üçün CRM təklif edir, OTOFFER sürücü ilə servisi birləşdirir, Avtomap və Radar.az kataloqdur. Onların saytlarında müştərinin hər əlavə işi təsdiqlədiyini görmədik. Biz buradan başlamışıq. ("Bizdən başqa heç kim yoxdur" deməyin.)

**Bazar nə qədərdir?**
2025-ci ilin sonunda ölkədə 1 676 080 minik avtomobili olub, onlardan 698 167-si Bakıda (Dövlət Statistika Komitəsi, "Transport 2026"). Servislərin dəqiq sayını tapmamışıq, onu sahibkarlarla söhbətdən öyrənirik.

**Necə pul qazanacaqsınız?**
Aylıq abunə: 29, 49 və 89 AZN. Bizim hesablamaya görə 50 servis ayda təxminən 3 100 AZN verir, xərclər çıxılmadan. Bu, başlanğıcdır, böyük gəlir deyil.

**Usta dəftərdən niyə imtina etsin?**
Ən böyük riskimiz budur. Ona görə ustanın ekranı sadədir: başla, şəkil çək, iş təklif et, hazırdır. Sınaqda məhz bunu yoxlayırıq.

**Müştəri borclu gedə bilər?**
Bəli, real servisdə belə olur. Proqram xəbərdarlıq edir və borcu siyahıda saxlayır.

**İnternet kəsilsə?**
CRM noutbukda və yerli Wi-Fi-da işləyir. Yalnız xəritənin şəkli internet istəyir.

**SMS və kartla ödəniş varmı?**
Hələ yox. WhatsApp hazır mətnlə açılır, ödəniş isə yalnız qeyd olunur. Real qoşulma üçün provayder və bank müqaviləsi lazımdır.

**Kodu özünüz yazmısınız?**
Düzünü deyin: süni intellektin köməyindən istifadə etmisinizsə, bunu gizlətməyin və kodu izah edə bildiyinizi göstərin. Fənnin bu barədə qaydasını əvvəlcədən müəllimdən soruşun.

**Maşın şəkilləri haradandır?**
12 maşının fotosu Wikimedia Commons-dandır, azad lisenziya ilə, müəllif hər fotonun altında yazılıb. Foto nümunədir, müştərinin öz maşını deyil. Siyahıda olmayan maşına oxşar kuzov göstərilir. Hissələrin şəkli kodla qurulub (three.js) və adındakı sözə görə seçilir.

**3D zaldakı Camry və BMW-ni özünüz çəkmisiniz?**
Xeyr, bunu açıq deyin. Kuzov modelləri Sketchfab-dandır, CC BY 4.0: Camry XV40 (tnikita) və BMW M5 F10 (Blueky). Bizim işimiz: 37 və 160 MB-lıq faylları 7 və 4 MB-a endirmək, lak, şüşə, işıq və döşəmə əksi, BMW-nin faraları və diskləri. Mənbələr `docs/menbeler.md` faylındadır.

**Nəyi test etmisiniz?**
26 avtomatik test var: hesab və borc, anbarın mənfi olmaması, statusların ardıcıllığı, bir servisin digərini görməməsi, ustanın hesabata girə bilməməsi, son hissənin iki dəfə satılmaması.

## PDF-dəki variantdan fərqlər

Slaydları bunlara uyğunlaşdırın:

- `complete()` borc olanda da işləyir, borc siyahıda qalır. PDF-də buna icazə yox idi.
- Hissə anbardan sətir yazılanda yox, müştəri təsdiqləyəndə çıxır.
- Anbar və ustalar artıq MVP-dədir, "sonra" siyahısında deyil.
- Overloading kodda var: `pay` və `complete`.
- Konsol demosu veb-səhifə ilə əvəz olunub.
- PDF-də altı ad var, bölgü isə beş nəfər üçündür.
