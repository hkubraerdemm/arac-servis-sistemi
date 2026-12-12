package com.klu.servis.dao;

import com.klu.servis.config.DBConnection;
import com.klu.servis.model.Randevu;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class RandevuDao {
    private static final int SAATLIK_SERVIS_KAPASITESI = 3;

    public void randevuOlustur(int musteriId, int aracId, int servisTuruId, LocalDate tarih, LocalTime saat, String aciklama) throws Exception {
        if (tarih.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("Geçmiş bir tarihe randevu oluşturulamaz!");
        }

        Connection conn = DBConnection.getInstance().getConnection();

        // İş Kuralı 1: Aynı araç için aynı tarih ve saatte aktif randevu çakışması kontrolü
        String cakismaSql = "SELECT COUNT(*) FROM randevular WHERE arac_id = ? AND randevu_tarihi = ? AND randevu_saati = ? AND durum != 'IPTAL_EDILDI'";
        try (PreparedStatement ps = conn.prepareStatement(cakismaSql)) {
            ps.setInt(1, aracId);
            ps.setDate(2, Date.valueOf(tarih));
            ps.setTime(3, Time.valueOf(saat));
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next() && rs.getInt(1) > 0) {
                    throw new IllegalStateException("Bu araç için seçilen tarih ve saatte zaten aktif bir randevu bulunuyor!");
                }
            }
        }

        // İş Kuralı 2: Servis istasyonu saatlik kapasite kontrolü
        String kapasiteSql = "SELECT COUNT(*) FROM randevular WHERE randevu_tarihi = ? AND randevu_saati = ? AND durum != 'IPTAL_EDILDI'";
        try (PreparedStatement ps = conn.prepareStatement(kapasiteSql)) {
            ps.setDate(1, Date.valueOf(tarih));
            ps.setTime(2, Time.valueOf(saat));
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next() && rs.getInt(1) >= SAATLIK_SERVIS_KAPASITESI) {
                    throw new IllegalStateException("Seçilen saat diliminde servis istasyonu kapasitesi dolu (Maksimum " + SAATLIK_SERVIS_KAPASITESI + " araç)!");
                }
            }
        }

        String ekleSql = "INSERT INTO randevular (musteri_id, arac_id, servis_turu_id, randevu_tarihi, randevu_saati, aciklama, durum) VALUES (?, ?, ?, ?, ?, ?, 'BEKLEMEDE')";
        try (PreparedStatement ps = conn.prepareStatement(ekleSql)) {
            ps.setInt(1, musteriId);
            ps.setInt(2, aracId);
            ps.setInt(3, servisTuruId);
            ps.setDate(4, Date.valueOf(tarih));
            ps.setTime(5, Time.valueOf(saat));
            ps.setString(6, aciklama.trim());
            ps.executeUpdate();
        }
    }

    public void randevuTarihSaatGuncelle(int randevuId, int aracId, LocalDate yeniTarih, LocalTime yeniSaat) throws Exception {
        if (yeniTarih.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("Geçmiş bir tarihe randevu güncellenemez!");
        }

        Connection conn = DBConnection.getInstance().getConnection();

        // Mevcut durum kontrolü: İş emrine dönüşmüş veya iptal edilmiş randevu güncellenemez
        try (PreparedStatement durumPs = conn.prepareStatement("SELECT durum FROM randevular WHERE id = ?")) {
            durumPs.setInt(1, randevuId);
            try (ResultSet rs = durumPs.executeQuery()) {
                if (rs.next()) {
                    String mevcutDurum = rs.getString("durum");
                    if ("IS_EMRINE_DONUSTU".equals(mevcutDurum) || "IPTAL_EDILDI".equals(mevcutDurum)) {
                        throw new IllegalStateException("İş emrine dönüşmüş veya iptal edilmiş randevunun tarih/saati değiştirilemez!");
                    }
                }
            }
        }

        // Aynı araç çakışma kontrolü (kendisi hariç)
        String cakismaSql = "SELECT COUNT(*) FROM randevular WHERE arac_id = ? AND randevu_tarihi = ? AND randevu_saati = ? AND durum != 'IPTAL_EDILDI' AND id != ?";
        try (PreparedStatement ps = conn.prepareStatement(cakismaSql)) {
            ps.setInt(1, aracId);
            ps.setDate(2, Date.valueOf(yeniTarih));
            ps.setTime(3, Time.valueOf(yeniSaat));
            ps.setInt(4, randevuId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next() && rs.getInt(1) > 0) {
                    throw new IllegalStateException("Bu araç için seçilen yeni tarih ve saatte zaten aktif bir randevu bulunuyor!");
                }
            }
        }

        // Saatlik kapasite kontrolü (kendisi hariç)
        String kapasiteSql = "SELECT COUNT(*) FROM randevular WHERE randevu_tarihi = ? AND randevu_saati = ? AND durum != 'IPTAL_EDILDI' AND id != ?";
        try (PreparedStatement ps = conn.prepareStatement(kapasiteSql)) {
            ps.setDate(1, Date.valueOf(yeniTarih));
            ps.setTime(2, Time.valueOf(yeniSaat));
            ps.setInt(3, randevuId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next() && rs.getInt(1) >= SAATLIK_SERVIS_KAPASITESI) {
                    throw new IllegalStateException("Yeni seçilen saat diliminde servis kapasitesi dolu (Maksimum " + SAATLIK_SERVIS_KAPASITESI + " araç)!");
                }
            }
        }

        String guncelleSql = "UPDATE randevular SET randevu_tarihi = ?, randevu_saati = ? WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(guncelleSql)) {
            ps.setDate(1, Date.valueOf(yeniTarih));
            ps.setTime(2, Time.valueOf(yeniSaat));
            ps.setInt(3, randevuId);
            ps.executeUpdate();
        }
    }

    public List<Randevu> randevulariGetir(Integer musteriIdFiltresi) throws SQLException {
        StringBuilder sql = new StringBuilder("""
                SELECT r.*, CONCAT(k.ad, ' ', k.soyad) AS musteri_ad,
                       a.plaka, CONCAT(a.marka, ' ', a.model) AS arac_bilgi,
                       s.ad AS servis_ad, s.taban_ucret
                FROM randevular r
                JOIN kullanicilar k ON r.musteri_id = k.id
                JOIN araclar a ON r.arac_id = a.id
                JOIN servis_turleri s ON r.servis_turu_id = s.id
                """);
        if (musteriIdFiltresi != null) {
            sql.append(" WHERE r.musteri_id = ? ");
        }
        sql.append(" ORDER BY r.randevu_tarihi DESC, r.randevu_saati DESC");

        List<Randevu> liste = new ArrayList<>();
        Connection conn = DBConnection.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            if (musteriIdFiltresi != null) {
                ps.setInt(1, musteriIdFiltresi);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    liste.add(new Randevu(
                            rs.getInt("id"),
                            rs.getInt("musteri_id"),
                            rs.getString("musteri_ad"),
                            rs.getInt("arac_id"),
                            rs.getString("plaka"),
                            rs.getString("arac_bilgi"),
                            rs.getInt("servis_turu_id"),
                            rs.getString("servis_ad"),
                            rs.getDouble("taban_ucret"),
                            rs.getDate("randevu_tarihi").toLocalDate(),
                            rs.getTime("randevu_saati").toLocalTime(),
                            rs.getString("aciklama"),
                            rs.getString("durum")
                    ));
                }
            }
        }
        return liste;
    }

    public boolean randevuDurumGuncelle(int randevuId, String yeniDurum) throws SQLException {
        String sql = "UPDATE randevular SET durum = ? WHERE id = ?";
        Connection conn = DBConnection.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, yeniDurum);
            ps.setInt(2, randevuId);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean randevuSil(int randevuId) throws SQLException {
        String sql = "DELETE FROM randevular WHERE id = ?";
        Connection conn = DBConnection.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, randevuId);
            return ps.executeUpdate() > 0;
        }
    }
}

