# Araç Servis ve Bakım Yönetim Sistemi

Kırklareli Üniversitesi Mühendislik Fakültesi Yazılım Mühendisliği Bölümü **Yazılım Mimarisi ve Tasarımı** dersi dönem projesidir (**PRJ-6**).

## Projenin Amacı

Müşterilerin araçlarını sisteme kaydedip servis randevusu oluşturabildiği, servis personelinin ve yöneticinin ise müşteri, araç, randevu, bakım, onarım ve iş emri süreçlerini yönetebildiği bir masaüstü uygulamasıdır. Uygulama nesne yönelimli programlama kavramlarını, UML modellemeyi, ilişkisel veritabanı tasarımını ve tasarım desenlerini çalışan bir sistemde bir araya getirir.

## Kullanılan Teknolojiler

| Katman | Teknoloji |
|---|---|
| Dil | Java 17 |
| Arayüz | JavaFX 21.0.2 (masaüstü uygulaması) |
| Veritabanı | MySQL (JDBC ile, `mysql-connector-j 8.3.0`) |
| Derleme | Maven (`javafx-maven-plugin 0.0.8`) |
| Diyagramlar | PlantUML |

## Özellikler

Uygulamada üç kullanıcı rolü vardır ve her rol yalnızca kendi ekranlarına erişir.

### Müşteri
- Müşteri olarak kayıt olma, giriş yapma, şifremi unuttum, profil/iletişim bilgilerini güncelleme
- Araç ekleme, güncelleme, silme (plaka, marka, model, model yılı, kilometre, araç tipi)
- Servis türü, tarih, saat ve açıklama girerek randevu oluşturma, tahmini tutarı görme
- Randevularını listeleme ve kurallara uygun şekilde iptal etme
- İş emri durumunu takip etme
- Araçlarının bakım/onarım geçmişini görüntüleme
- İş emri durumu değişince oluşan bildirimleri görme

### Servis Personeli
- Müşteri ve araç arama (plaka, ad, soyad, telefon)
- Müşteri ve araç kaydı oluşturma, araç kilometresini güncelleme
- Randevuları tarih, müşteri, plaka ve servis türüne göre filtreleme
- Randevu onaylama, iptal etme, tarih/saat güncelleme
- Randevu için usta atayıp iş emri oluşturma, ekstra hizmet ekleme
- İş emri durumunu ilerletme veya iptal etme
- Servis geçmişi sorgulama

### Yönetici
- Kullanıcı ve personel ekleme, güncelleme, silme, role göre listeleme
- Servis türü ve fiyat tanımlama, güncelleme, silme
- Tüm randevu ve iş emirlerini listeleme; randevu onaylama, iptal etme, silme
- İş emri oluşturma, durum ilerletme, iptal etme, ücret/not güncelleme, silme
- Aylık işletme raporu ve servis yoğunluk özeti

## İş Kuralları

- Geçmiş bir tarihe randevu oluşturulamaz veya güncellenemez.
- Aynı araç için aynı tarih ve saatte birden fazla aktif randevu oluşturulamaz.
- Servis istasyonunun saatlik kapasitesi **3 araçtır**, kapasite dolunca yeni randevu alınamaz.
- Müşteri yalnızca **Beklemede** veya **Onaylandı** durumundaki randevusunu iptal edebilir.
- İş emrine dönüşmüş veya iptal edilmiş randevunun tarih/saati değiştirilemez.
- İş emri durum geçişleri tutarlıdır: teslim edilmiş veya iptal edilmiş iş emri ilerletilemez ya da iptal edilemez, tamamlanmış iş emri iptal edilemez.
- İş emri tamamlandığında aracın servis geçmişi otomatik güncellenir ve müşteriye bildirim oluşturulur.
- Müşteriler yalnızca kendi profil, araç, randevu ve iş emri kayıtlarına erişebilir. Personel ve yönetici ekranları rol bazında ayrıdır.
- Şifreler veritabanında SHA-256 özeti olarak saklanır.

## Uygulama Mimarisi

Uygulama katmanlı bir yapıdadır. Her katman kendi pakette bulunur:

```
src/main/java/com/klu/servis/
├── MainApp.java          Giriş ekranı ve ana pencere
├── config/               DBConnection (Singleton)
├── model/                Kullanici, Musteri, ServisPersoneli, Yonetici,
│                         Arac, BinekArac, TicariArac, Randevu, IsEmri, ServisTuru
├── dao/                  KullaniciDao, AracDao, RandevuDao, IsEmriDao, ServisTuruDao
├── ui/                   MusteriPanel, PersonelPanel, YoneticiPanel, UIHelper
└── pattern/
    ├── factory/          KullaniciFactory, AracFactory
    ├── state/            IsEmriDurumu ve 6 durum sınıfı
    ├── observer/         IsEmriObserver, MusteriBildirimObserver, ServisGecmisiObserver
    ├── strategy/         UcretHesaplamaStrategy, Standart/Agir strateji, UcretHesaplayici
    └── decorator/        BakimHizmeti, HizmetDecorator ve ekstra hizmet dekoratörleri
```

- **ui:** JavaFX ekranları (rol başına bir panel)
- **dao:** SQL işlemleri, iş kuralı kontrolleri ve transaction yönetimi
- **model:** Alan nesneleri ve Abstract Class'lar
- **pattern:** Tasarım desenlerinin uygulandığı sınıflar

### Kullanılan Tasarım Desenleri (6)

| Desen | Türü | Projedeki yeri |
|---|---|---|
| Singleton | Zorunlu | `DBConnection`: tek veritabanı bağlantısı |
| Factory | Zorunlu | `KullaniciFactory`, `AracFactory`: rol ve araç tipine göre nesne oluşturma |
| Observer | Zorunlu | İş emri durumu değişince müşteri bildirimi ve servis geçmişi kaydı |
| State | Zorunlu | `IsEmriDurumu` ve 6 durum sınıfı: iş emri durum geçişleri |
| Strategy | Ek | Standart ve ağır bakım ücret tarifesi |
| Decorator | Ek | Yağ-filtre ve fren balatası gibi ekstra hizmetlerin maliyete eklenmesi |

**Abstract Class'lar:** `Kullanici` (alt sınıflar: `Musteri`, `ServisPersoneli`, `Yonetici`), `Arac` (alt sınıflar: `BinekArac`, `TicariArac`) ve `HizmetDecorator`.

Her desenin amacı, uygulandığı sınıflar ve kullanılmasaydı ortaya çıkacak sorun [docs/TASARIM_DESENLERI.md](docs/TASARIM_DESENLERI.md) dosyasında ayrıntılı olarak açıklanmıştır.

## Diyagramlar

### Use-Case Diyagramı
![Use-Case](docs/usecase.png)

### ER Diyagramı
![ER](docs/er.png)

### Sınıf Diyagramları
![Abstract Class'lar](docs/class-abstract.png)
![State ve Observer](docs/class-state-observer.png)
![İş Emri Durum Geçişleri](docs/state-gecisleri.png)
![Diğer Desenler](docs/class-diger-desenler.png)

### Sequence Diyagramları
![İş Emri İlerletme](docs/sequence-is-emri-ilerlet.png)
![Randevu Oluşturma](docs/sequence-randevu-olustur.png)

Diyagramların PlantUML kaynak dosyaları (`.puml`) `docs/` klasöründe bulunur.

## Kurulum ve Çalıştırma

### Gereksinimler
- JDK 17 veya üzeri
- Apache Maven
- MySQL Server (MAMP, XAMPP veya doğrudan kurulum)

### 1. Projeyi indirin
```bash
git clone <REPO_LINKI>
cd arac-servis-sistemi
```

### 2. Veritabanını oluşturun
MySQL'e bağlanıp `sql/schema.sql` dosyasını çalıştırın. Dosya `arac_servis_db` veritabanını, tüm tabloları ve örnek başlangıç verilerini oluşturur. Dosya tekrar çalıştırıldığında hata vermez.

```bash
mysql -u root -p < sql/schema.sql
```

(MAMP kullanıyorsanız MySQL portu genellikle `8889`'dur. phpMyAdmin üzerinden dosyayı içe aktarabilirsiniz.)

### 3. Bağlantı ayarlarını yapın
Varsayılan ayarlar `src/main/resources/config.properties` dosyasındadır:

```properties
db.url=jdbc:mysql://localhost:8889/arac_servis_db?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true
db.user=root
db.password=root
```

Kendi MySQL portunuz (örneğin `3306`), kullanıcı adınız ve şifreniz farklıysa bu değerleri değiştirin. Alternatif olarak, uygulamanın çalıştırıldığı klasöre aynı içerikte bir `config.properties` dosyası koyarsanız önce o dosya okunur.

### 4. Uygulamayı çalıştırın
```bash
mvn javafx:run
```

IntelliJ IDEA kullanıyorsanız projeyi Maven projesi olarak açıp `MainApp` sınıfını çalıştırabilirsiniz.

### Örnek Giriş Bilgileri

| Rol | E-posta | Şifre |
|---|---|---|
| Yönetici | `admin@servis.com` | `1234` |
| Servis Personeli | `usta@servis.com` | `1234` |
| Müşteri | `musteri@servis.com` | `1234` |

Örnek kullanıcıların şifreleri ilk girişte otomatik olarak SHA-256 özetine dönüştürülür.

## Ekip Üyeleri

| Ad Soyad | Öğrenci No | GitHub |
|---|---|---|
| Esma Kalınsazlıoğlu | 1230505801 | [@engineeresmakalinsaz](https://github.com/engineeresmakalinsaz) |
| Sümeyye Sel | 1240505014 | [@1240505014](https://github.com/1240505014) |
| Hatice Kübra Erdem | 1240505024 | [@hkubraerdemm](https://github.com/hkubraerdemm) |
