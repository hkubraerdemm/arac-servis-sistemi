CREATE DATABASE IF NOT EXISTS arac_servis_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE arac_servis_db;

-- 1. Kullanıcılar Tablosu (Müşteri, Servis Personeli, Yönetici)
CREATE TABLE IF NOT EXISTS kullanicilar (
                                            id INT AUTO_INCREMENT PRIMARY KEY,
                                            ad VARCHAR(50) NOT NULL,
    soyad VARCHAR(50) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    telefon VARCHAR(20) NOT NULL,
    sifre VARCHAR(100) NOT NULL,
    rol ENUM('MUSTERI', 'SERVIS_PERSONELI', 'YONETICI') NOT NULL,
    uzmanlik_alani VARCHAR(100) NULL
    );

-- 2. Araçlar Tablosu
CREATE TABLE IF NOT EXISTS araclar (
                                       id INT AUTO_INCREMENT PRIMARY KEY,
                                       musteri_id INT NOT NULL,
                                       plaka VARCHAR(15) NOT NULL UNIQUE,
    marka VARCHAR(50) NOT NULL,
    model VARCHAR(50) NOT NULL,
    model_yili INT NOT NULL,
    kilometre INT NOT NULL DEFAULT 0,
    arac_tipi ENUM('BINEK', 'TICARI') NOT NULL DEFAULT 'BINEK',
    FOREIGN KEY (musteri_id) REFERENCES kullanicilar(id) ON DELETE CASCADE
    );

-- 3. Servis Türleri Tablosu (Yönetici tarafından tanımlanır)
CREATE TABLE IF NOT EXISTS servis_turleri (
                                              id INT AUTO_INCREMENT PRIMARY KEY,
                                              ad VARCHAR(80) NOT NULL UNIQUE,
    aciklama VARCHAR(255),
    taban_ucret DECIMAL(10, 2) NOT NULL
    );

-- 4. Servis Randevuları Tablosu
-- Not: İptal edilen randevuların aynı slota tekrar alınabilmesi için aktif çakışma kontrolü uygulama katmanında yapılır.
CREATE TABLE IF NOT EXISTS randevular (
                                          id INT AUTO_INCREMENT PRIMARY KEY,
                                          musteri_id INT NOT NULL,
                                          arac_id INT NOT NULL,
                                          servis_turu_id INT NOT NULL,
                                          randevu_tarihi DATE NOT NULL,
                                          randevu_saati TIME NOT NULL,
                                          aciklama TEXT,
                                          durum ENUM('BEKLEMEDE', 'ONAYLANDI', 'IPTAL_EDILDI', 'IS_EMRINE_DONUSTU') NOT NULL DEFAULT 'BEKLEMEDE',
    FOREIGN KEY (musteri_id) REFERENCES kullanicilar(id),
    FOREIGN KEY (arac_id) REFERENCES araclar(id),
    FOREIGN KEY (servis_turu_id) REFERENCES servis_turleri(id),
    INDEX idx_arac_tarih_saat (arac_id, randevu_tarihi, randevu_saati)
    );

-- 5. İş Emirleri Tablosu
CREATE TABLE IF NOT EXISTS is_emirleri (
                                           id INT AUTO_INCREMENT PRIMARY KEY,
                                           randevu_id INT NULL,
                                           arac_id INT NOT NULL,
                                           personel_id INT NOT NULL,
                                           yapilacak_islemler TEXT NOT NULL,
                                           aciklama TEXT,
                                           tahmini_maliyet DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
    nihai_ucret DECIMAL(10, 2) NULL,
    durum ENUM('BEKLIYOR', 'ISLEME_ALINDI', 'BAKIM_DEVAM_EDIYOR', 'TAMAMLANDI', 'TESLIM_EDILDI', 'IPTAL_EDILDI') NOT NULL DEFAULT 'BEKLIYOR',
    olusturma_tarihi TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (randevu_id) REFERENCES randevular(id),
    FOREIGN KEY (arac_id) REFERENCES araclar(id),
    FOREIGN KEY (personel_id) REFERENCES kullanicilar(id)
    );

-- 6. Araç Servis Geçmişi Tablosu (Observer ile otomatik beslenir)
CREATE TABLE IF NOT EXISTS servis_gecmisi (
                                              id INT AUTO_INCREMENT PRIMARY KEY,
                                              arac_id INT NOT NULL,
                                              is_emri_id INT NOT NULL,
                                              islem_ozeti TEXT NOT NULL,
                                              toplam_ucret DECIMAL(10, 2) NOT NULL,
    tamamlanma_tarihi TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (arac_id) REFERENCES araclar(id),
    FOREIGN KEY (is_emri_id) REFERENCES is_emirleri(id)
    );

-- 7. Müşteri Bildirimleri Tablosu (Observer ile kalıcı ve müşteriye özel kaydedilir)
CREATE TABLE IF NOT EXISTS bildirimler (
                                           id INT AUTO_INCREMENT PRIMARY KEY,
                                           musteri_id INT NOT NULL,
                                           is_emri_id INT NULL,
                                           mesaj VARCHAR(255) NOT NULL,
    olusturma_tarihi TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (musteri_id) REFERENCES kullanicilar(id) ON DELETE CASCADE,
    FOREIGN KEY (is_emri_id) REFERENCES is_emirleri(id) ON DELETE SET NULL
    );

-- Örnek Başlangıç Verileri (Tekrar çalıştırıldığında hata vermez)
INSERT IGNORE INTO kullanicilar (id, ad, soyad, email, telefon, sifre, rol, uzmanlik_alani) VALUES
    (1, 'Ahmet', 'Yılmaz', 'admin@servis.com', '05550000001', '1234', 'YONETICI', NULL),
    (2, 'Mehmet', 'Kaya', 'usta@servis.com', '05550000002', '1234', 'SERVIS_PERSONELI', 'Motor ve Fren Sistemleri'),
    (3, 'Zeynep', 'Demir', 'musteri@servis.com', '05550000003', '1234', 'MUSTERI', NULL);

INSERT IGNORE INTO servis_turleri (id, ad, aciklama, taban_ucret) VALUES
    (1, 'Periyodik Bakım', 'Yağ, yağ filtresi, hava ve polen filtresi değişimi', 3500.00),
    (2, 'Fren Sistemi Kontrolü', 'Ön/arka balata ve disk kontrolü, hidrolik testi', 1800.00),
    (3, 'Bilgisayarlı Arıza Tespiti', 'OBD cihazı ile elektronik hata kodu taraması', 950.00);

INSERT IGNORE INTO araclar (id, musteri_id, plaka, marka, model, model_yili, kilometre, arac_tipi) VALUES
    (1, 3, '39 ABC 123', 'Toyota', 'Corolla', 2021, 64500, 'BINEK');
