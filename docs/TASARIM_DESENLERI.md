# Tasarım Desenleri ve Abstract Class Kullanımı

Araç Servis ve Bakım Yönetim Sistemi (PRJ-6) projesinde toplam **6 tasarım deseni** ve **3 Abstract Class** kullanılmıştır.

| # | Desen | Türü | Ana sınıflar | Çözdüğü problem |
|---|-------|------|--------------|-----------------|
| 1 | Singleton | Zorunlu | `DBConnection` | Tek veritabanı bağlantısı, tek erişim noktası |
| 2 | Factory | Zorunlu | `KullaniciFactory`, `AracFactory` | Nesne oluşturma kararını tek yerde toplamak |
| 3 | Observer | Zorunlu | `IsEmriObserver`, `MusteriBildirimObserver`, `ServisGecmisiObserver` | İş emri durumu değişince otomatik bildirim ve geçmiş kaydı |
| 4 | State | Zorunlu | `IsEmriDurumu` ve 6 durum sınıfı | İş emrinin durumuna göre davranışı ve geçerli geçişleri yönetmek |
| 5 | Strategy | Ek (seçilen) | `UcretHesaplamaStrategy`, `StandartBakimStrategy`, `AgirBakimStrategy`, `UcretHesaplayici` | Ücret hesaplama tarifesini çalışma anında değiştirebilmek |
| 6 | Decorator | Ek (seçilen) | `BakimHizmeti`, `TemelBakimHizmeti`, `HizmetDecorator`, `YagFiltreDegisimiDecorator`, `FrenBalataDegisimiDecorator` | Temel hizmete isteğe bağlı ekstra işlemler ve maliyet eklemek |

İlgili diyagramlar: `classabstract.png`, `stateobserver.png`, `stategecis.png`, `digerdesenler.png`, `sequenceisemri.png`, `sequencerandevu.png`, `erdiyagrami.png`, `usecasediyagrami.png`.

---

## 1. Singleton Deseni

**Amaç:** Bir sınıfın uygulama boyunca yalnızca tek bir örneğinin bulunmasını ve bu örneğe global bir erişim noktası sağlanmasını garanti etmek.

**Projedeki sınıf:** `com.klu.servis.config.DBConnection`

**Nasıl uygulandı:**
- Yapıcı metot `private` olduğundan dışarıdan `new DBConnection()` yapılamaz.
- Tek örnek `private static DBConnection instance` alanında tutulur.
- `public static synchronized getInstance()` metodu örneği oluşturur ve döndürür. Bağlantı kapanmışsa yeniden oluşturur.
- Bağlantı bilgileri `config.properties` dosyasından okunur.

**Kullanıldığı yerler:** `KullaniciDao`, `AracDao`, `RandevuDao`, `IsEmriDao`, `ServisTuruDao` ile `MusteriBildirimObserver` ve `ServisGecmisiObserver` aynı bağlantıyı `DBConnection.getInstance().getConnection()` ile alır.

**Neden gerekli:** İş emri durumu ilerletilirken `IsEmriDao` işlemi bir transaction içinde (`setAutoCommit(false)`) yürütür. Observer'lar da veritabanına yazdığı için aynı bağlantıyı kullanmak zorundadır. Böylece bildirim kaydı, servis geçmişi kaydı ve durum güncellemesi **tek bir commit veya rollback** ile tutarlı biçimde tamamlanır.

**Kullanılmasaydı:** Her sınıf kendi bağlantısını açardı. Gereksiz çok sayıda bağlantı oluşurdu ve observer'ların yazdığı kayıtlar, DAO'nun transaction'ının dışında kalıp rollback'ten etkilenmezdi. Bu da tutarsız veriye yol açardı.

---

## 2. Factory Deseni

**Amaç:** Nesne oluşturma sürecini kapsüllemek. Hangi somut sınıfın oluşturulacağı kararı tek bir yerde verilir, kullanan kod yalnızca soyut türle çalışır.

**Projedeki sınıflar:**
- `KullaniciFactory.kullaniciOlustur(rol, ...)`: `Kullanici` türünde `Musteri`, `ServisPersoneli` veya `Yonetici` döndürür.
- `AracFactory.aracOlustur(aracTipi, ...)`: `Arac` türünde `BinekArac` veya `TicariArac` döndürür.

**Kullanıldığı yerler:**
- `KullaniciDao.girisYap()`: Veritabanından okunan `rol` değerine göre doğru kullanıcı nesnesi oluşturulur.
- `AracDao.satirdanAracOlustur()`: Veritabanındaki `arac_tipi` değerine göre doğru araç nesnesi oluşturulur.

**Neden gerekli:** Veritabanında roller ve araç tipleri metin olarak tutulur (`MUSTERI`, `TICARI` gibi). Bunların nesneye dönüştürülmesi tek yerde yapıldığı için DAO sınıfları alt sınıfları tanımaz, yalnızca `Kullanici` ve `Arac` soyut türleriyle çalışır. Arayüz de `getYetkiliMenuler()` ve `getBakimKatsayisi()` gibi metotları alt sınıfı bilmeden çağırır (polimorfizm).

**Kullanılmasaydı:** Her DAO metodunda rol ve tipe göre `new Musteri(...)`, `new TicariArac(...)` gibi koşullar tekrarlanırdı. Yeni bir rol veya araç tipi eklendiğinde bütün bu yerler tek tek değiştirilmek zorunda kalırdı.

> Not: Factory metodunun içinde rol/tip seçimi için `switch` / `if` bulunur. Bu, deseni taklit etmek için değil, kararın **kapsüllendiği tek nokta** olduğu içindir. Asıl amaç, bu kararın uygulamanın geri kalanına yayılmasını engellemektir.

---

## 3. Observer Deseni

**Amaç:** Bir nesnenin durumu değiştiğinde, ona bağlı diğer nesnelerin otomatik olarak bilgilendirilmesini sağlamak. Gözlemlenen nesne, gözlemcilerin ne yaptığını bilmez.

**Projedeki sınıflar:**
- **Konu (Subject):** `IsEmri`. Gözlemci listesi (`observers`), `observerEkle()` ve durum değişince çağrılan `setDurum()` metodu vardır.
- **Gözlemci arayüzü:** `IsEmriObserver` (`durumDegisti(isEmri, eskiDurum, yeniDurum)`)
- **Somut gözlemciler:**
  - `MusteriBildirimObserver`: Durum değişince aracın sahibi olan müşteri için `bildirimler` tablosuna kalıcı bir bildirim yazar.
  - `ServisGecmisiObserver`: İş emri **Tamamlandı** veya **Teslim Edildi** durumuna geçince `servis_gecmisi` tablosuna kayıt ekler (aynı iş emri için tekrar kayıt eklenmesini engeller).

**Nasıl çalışıyor:** `IsEmriDao.isEmriDurumIlerlet()` iş emrine iki gözlemciyi ekler ve durumu ilerletir. `IsEmri.setDurum()` yeni durumu atayıp kayıtlı tüm gözlemcilerin `durumDegisti()` metodunu çağırır. İptal işleminde (`isEmriIptalEt`) yalnızca müşteri bildirimi gözlemcisi eklenir.

**Neden gerekli:** Müşteri bilgilendirmesi ve servis geçmişi güncellemesi iş emrinin kendi işi değildir. Gözlemciler sayesinde `IsEmri` ve durum sınıfları bu detaylardan habersiz kalır.

**Kullanılmasaydı:** Bildirim ve geçmiş kaydı kodu doğrudan `IsEmri` veya `IsEmriDao` içine yazılırdı. Yeni bir tepki (örneğin SMS gönderme) eklemek için mevcut sınıfları değiştirmek gerekirdi. Her yerde bu kodun tekrar edilmesi ve unutulması riski olurdu.

---

## 4. State Deseni

**Amaç:** Bir nesnenin iç durumuna göre davranışını değiştirmesini sağlamak ve durum geçişlerini yönetmek.

**Projedeki sınıflar:**
- **Durum arayüzü:** `IsEmriDurumu` (`ilerlet(IsEmri)`, `iptalEt(IsEmri)`, `getDurumKodu()`, `getGorunenAd()`)
- **Somut durumlar:** `BekliyorState`, `IslemeAlindiState`, `BakimDevamEdiyorState`, `TamamlandiState`, `TeslimEdildiState`, `IptalEdildiState`
- **Bağlam (Context):** `IsEmri` (`durum` alanını tutar, `sonrakiAsamayaGec()` ve `iptalEt()` çağrılarını mevcut duruma devreder)

**Durum geçişleri:**

| Mevcut durum | `ilerlet()` | `iptalEt()` |
|---|---|---|
| Bekliyor | İşleme Alındı | İptal Edildi |
| İşleme Alındı | Bakım/Onarım Devam Ediyor | İptal Edildi |
| Bakım/Onarım Devam Ediyor | Tamamlandı | İptal Edildi |
| Tamamlandı | Teslim Edildi | Hata (`IllegalStateException`) |
| Teslim Edildi | Hata | Hata |
| İptal Edildi | Hata | Hata |

Geçersiz bir geçiş denendiğinde ilgili durum sınıfı `IllegalStateException` fırlatır. Arayüz bunu yakalayıp "State Geçiş Kuralı" uyarısı olarak gösterir. Bu şekilde **teslim edilmiş veya iptal edilmiş iş emri uygun olmayan bir duruma geçirilemez**. (`stategecis.png` bu geçişleri gösterir.)

**Veritabanı ile ilişki:** Durum veritabanında `durum` sütununda metin olarak saklanır. Okunurken `IsEmri.veritabanindanDurumYukle()` metodu bu kodu ilgili State nesnesine çevirir. Bu yalnızca bir eşleştirmedir, geçiş kuralları durum sınıflarındadır.

**Neden gerekli:** Her durumun neye izin verdiği kendi sınıfında tanımlıdır. Yeni bir durum eklemek için yalnızca yeni bir sınıf yazmak ve ilgili geçişi bağlamak yeterlidir.

**Kullanılmasaydı:** `IsEmri` veya DAO içinde "şu durumdaysa şunu yap" şeklinde uzun `if-else` / `switch` blokları olurdu. Her yeni durumda bu bloklar tek tek güncellenir, bir geçiş kuralını unutmak tutarsız kayıtlara yol açardı.

---

## 5. Strategy Deseni (ekstra desen 1)

**Amaç:** Bir işlemi yapmanın birden fazla yolunu (algoritmayı) ayrı sınıflara koyup çalışma anında birini seçebilmek.

**Projedeki sınıflar:**
- **Strateji arayüzü:** `UcretHesaplamaStrategy` (`hesapla(tabanUcret, arac)`, `getStratejiAdi()`)
- **Somut stratejiler:**
  - `StandartBakimStrategy`: `taban ücret × araç bakım katsayısı`
  - `AgirBakimStrategy`: `(taban ücret × 1.25) × araç bakım katsayısı`
- **Bağlam:** `UcretHesaplayici` (seçili stratejiyi tutar, `tutarHesapla()` ile ona devreder)

**Araç katsayısı:** `Arac` soyut sınıfının `getBakimKatsayisi()` metodu binek araçta `1.0`, ticari araçta `1.35` döndürür. Strateji bu değeri kullanır, araç tipini ayrıca kontrol etmez.

**Kullanıldığı yerler:**
- `MusteriPanel`: Randevu oluşturulurken seçilen tarifeye göre "Tahmini Tutar" gösterilir.
- `PersonelPanel`: İş emri açılırken tarife seçilir ve maliyet hesaplanır.
- `YoneticiPanel`: İş emri açarken standart tarife kullanılır.

**Neden gerekli:** Tarife türü kullanıcı tarafından çalışma anında seçilir. Yeni bir tarife (örneğin acil servis tarifesi) yalnızca yeni bir strateji sınıfı yazılarak eklenebilir, mevcut hesaplama kodu değişmez.

**Kullanılmasaydı:** Ücret hesabı tek bir metotta `if (tarife == ...)` koşullarıyla yapılır, her yeni tarifede bu metot genişletilirdi ve hata riski artardı.

---

## 6. Decorator Deseni (ekstra desen 2)

**Amaç:** Bir nesneye, sınıfını değiştirmeden veya alt sınıf türetmeden, çalışma anında yeni sorumluluklar eklemek.

**Projedeki sınıflar:**
- **Bileşen arayüzü:** `BakimHizmeti` (`getAciklama()`, `getMaliyet()`)
- **Temel bileşen:** `TemelBakimHizmeti` (servis adı ve taban maliyet)
- **Soyut dekoratör:** `HizmetDecorator` (sarmaladığı `BakimHizmeti` nesnesini tutar ve çağrıları ona iletir)
- **Somut dekoratörler:**
  - `YagFiltreDegisimiDecorator`: Açıklamaya "Motor Yağı ve Filtre Seti" ekler, maliyete **1.450 TL** ekler.
  - `FrenBalataDegisimiDecorator`: Açıklamaya "Ön/Arka Fren Balatası" ekler, maliyete **2.100 TL** ekler.

**Kullanıldığı yer:** `PersonelPanel` ve `YoneticiPanel` iş emri açılırken seçilen servis `TemelBakimHizmeti` olarak oluşturulur. İşaretlenen ekstra işlemlere göre sırayla ilgili dekoratör ile sarmalanır. Sonuçta `hizmet.getAciklama()` iş emrinin "yapılacak işlemler" alanına, `hizmet.getMaliyet()` iş emrinin maliyetine yazılır.

**Neden gerekli:** Ekstra işlemlerin hangi kombinasyonla seçileceği önceden bilinmez (yok, yalnızca yağ, yalnızca balata veya ikisi birden). Dekoratörler bu kombinasyonları iç içe sarmalayarak üretir.

**Kullanılmasaydı:** Her kombinasyon için ayrı bir alt sınıf (`YagliBakim`, `BalataliBakim`, `YagliVeBalataliBakim` ...) yazmak gerekirdi. Eklenecek her yeni ekstra işlemle sınıf sayısı katlanarak artardı.

---

## Abstract Class Kullanımı

Projede 3 Abstract Class bulunur. Hepsi ortak alanları ve ortak davranışı tanımlar, her birinin somut alt sınıfları vardır. (`classabstract.png`)

| Abstract Class | Ortak içerik | Soyut metotlar | Somut alt sınıflar |
|---|---|---|---|
| `Kullanici` | `id`, `ad`, `soyad`, `email`, `telefon`, `rol`, `getTamAd()` | `getYetkiliMenuler()`, `getRolBasligi()` | `Musteri`, `ServisPersoneli`, `Yonetici` |
| `Arac` | `id`, `musteriId`, `plaka`, `marka`, `model`, `modelYili`, `kilometre`, `getOzet()` | `getBakimKatsayisi()`, `getAracTipiAdi()` | `BinekArac`, `TicariArac` |
| `HizmetDecorator` | Sarmalanan `BakimHizmeti` nesnesi ve çağrıları iletme | (`BakimHizmeti` arayüzünü uygular) | `YagFiltreDegisimiDecorator`, `FrenBalataDegisimiDecorator` |

- **`Kullanici`:** Her rolün menüleri farklıdır. Rol bazlı yetkilendirme, arayüzün `getYetkiliMenuler()` ile hangi ekranları göstereceğini belirlemesiyle sağlanır.
- **`Arac`:** Binek ve ticari araçların bakım katsayısı farklıdır. Ücret hesaplama (Strategy) bu katsayıyı polimorfik olarak kullanır.
- **`HizmetDecorator`:** Decorator deseninin soyut tabanıdır.
