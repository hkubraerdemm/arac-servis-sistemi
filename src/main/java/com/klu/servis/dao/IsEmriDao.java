package com.klu.servis.dao;

import com.klu.servis.config.DBConnection;
import com.klu.servis.model.IsEmri;
import com.klu.servis.pattern.observer.MusteriBildirimObserver;
import com.klu.servis.pattern.observer.ServisGecmisiObserver;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class IsEmriDao {

    public void isEmriOlustur(Integer randevuId, int aracId, int personelId, String yapilacakIslemler, String aciklama, double maliyet) throws SQLException {
        String sql = """
                INSERT INTO is_emirleri (randevu_id, arac_id, personel_id, yapilacak_islemler, aciklama, tahmini_maliyet, nihai_ucret, durum)
                VALUES (?, ?, ?, ?, ?, ?, ?, 'BEKLIYOR')
                """;
        Connection conn = DBConnection.getInstance().getConnection();
        boolean oncekiAutoCommit = conn.getAutoCommit();
        try {
            conn.setAutoCommit(false);

            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                if (randevuId != null) {
                    ps.setInt(1, randevuId);
                } else {
                    ps.setNull(1, Types.INTEGER);
                }
                ps.setInt(2, aracId);
                ps.setInt(3, personelId);
                ps.setString(4, yapilacakIslemler);
                ps.setString(5, aciklama);
                ps.setDouble(6, maliyet);
                ps.setDouble(7, maliyet);
                ps.executeUpdate();
            }

            if (randevuId != null) {
                try (PreparedStatement psRandevu = conn.prepareStatement("UPDATE randevular SET durum = 'IS_EMRINE_DONUSTU' WHERE id = ?")) {
                    psRandevu.setInt(1, randevuId);
                    psRandevu.executeUpdate();
                }
            }

            conn.commit();
        } catch (SQLException ex) {
            conn.rollback();
            throw ex;
        } finally {
            conn.setAutoCommit(oncekiAutoCommit);
        }
    }

    public List<IsEmri> isEmirleriniGetir(Integer musteriIdFiltresi) throws SQLException {
        StringBuilder sql = new StringBuilder("""
                SELECT ie.*, a.plaka,
                       CONCAT(p.ad, ' ', p.soyad, ' [', COALESCE(p.uzmanlik_alani, 'Genel'), ']') AS personel_ad
                FROM is_emirleri ie
                JOIN araclar a ON ie.arac_id = a.id
                JOIN kullanicilar p ON ie.personel_id = p.id
                """);
        if (musteriIdFiltresi != null) {
            sql.append(" WHERE a.musteri_id = ? ");
        }
        sql.append(" ORDER BY ie.id DESC");

        List<IsEmri> liste = new ArrayList<>();
        Connection conn = DBConnection.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            if (musteriIdFiltresi != null) {
                ps.setInt(1, musteriIdFiltresi);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    double ucret = rs.getDouble("nihai_ucret") > 0 ? rs.getDouble("nihai_ucret") : rs.getDouble("tahmini_maliyet");
                    IsEmri ie = new IsEmri(
                            rs.getInt("id"),
                            rs.getInt("arac_id"),
                            rs.getString("plaka"),
                            rs.getString("yapilacak_islemler"),
                            ucret
                    );
                    ie.setPersonelAdSoyad(rs.getString("personel_ad"));
                    ie.setAciklama(rs.getString("aciklama"));
                    ie.veritabanindanDurumYukle(rs.getString("durum"));
                    liste.add(ie);
                }
            }
        }
        return liste;
    }

    public void isEmriDurumIlerlet(IsEmri isEmri) throws SQLException {
        String oncekiDurumKodu = isEmri.getDurum().getDurumKodu();
        Connection conn = DBConnection.getInstance().getConnection();
        boolean oncekiAutoCommit = conn.getAutoCommit();
        try {
            conn.setAutoCommit(false);

            isEmri.observerEkle(new MusteriBildirimObserver());
            isEmri.observerEkle(new ServisGecmisiObserver());
            isEmri.sonrakiAsamayaGec();

            veritabanindaDurumGuncelle(isEmri.getId(), isEmri.getDurum().getDurumKodu());

            conn.commit();
        } catch (SQLException ex) {
            conn.rollback();
            isEmri.veritabanindanDurumYukle(oncekiDurumKodu);
            throw ex;
        } catch (RuntimeException rex) {
            conn.rollback();
            isEmri.veritabanindanDurumYukle(oncekiDurumKodu);
            throw rex;
        } finally {
            conn.setAutoCommit(oncekiAutoCommit);
        }
    }

    public void isEmriIptalEt(IsEmri isEmri) throws SQLException {
        isEmri.observerEkle(new MusteriBildirimObserver());
        isEmri.iptalEt();

        veritabanindaDurumGuncelle(isEmri.getId(), isEmri.getDurum().getDurumKodu());
    }

    public boolean isEmriUcretVeAciklamaGuncelle(int isEmriId, double yeniUcret, String yeniAciklama) throws SQLException {
        Connection conn = DBConnection.getInstance().getConnection();
        try (PreparedStatement ps1 = conn.prepareStatement("UPDATE is_emirleri SET nihai_ucret = ?, aciklama = ? WHERE id = ?")) {
            ps1.setDouble(1, yeniUcret);
            ps1.setString(2, yeniAciklama.trim());
            ps1.setInt(3, isEmriId);
            ps1.executeUpdate();
        }
        try (PreparedStatement ps2 = conn.prepareStatement("UPDATE servis_gecmisi SET toplam_ucret = ? WHERE is_emri_id = ?")) {
            ps2.setDouble(1, yeniUcret);
            ps2.setInt(2, isEmriId);
            ps2.executeUpdate();
        }
        return true;
    }

    public boolean isEmriSil(int isEmriId) throws SQLException {
        Connection conn = DBConnection.getInstance().getConnection();
        boolean oncekiAutoCommit = conn.getAutoCommit();
        try {
            conn.setAutoCommit(false);
            try (PreparedStatement ps1 = conn.prepareStatement("DELETE FROM servis_gecmisi WHERE is_emri_id = ?")) {
                ps1.setInt(1, isEmriId);
                ps1.executeUpdate();
            }
            boolean silindi;
            try (PreparedStatement ps2 = conn.prepareStatement("DELETE FROM is_emirleri WHERE id = ?")) {
                ps2.setInt(1, isEmriId);
                silindi = ps2.executeUpdate() > 0;
            }
            conn.commit();
            return silindi;
        } catch (SQLException ex) {
            conn.rollback();
            throw ex;
        } finally {
            conn.setAutoCommit(oncekiAutoCommit);
        }
    }

    private void veritabanindaDurumGuncelle(int isEmriId, String yeniDurumKodu) throws SQLException {
        String sql = "UPDATE is_emirleri SET durum = ? WHERE id = ?";
        Connection conn = DBConnection.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, yeniDurumKodu);
            ps.setInt(2, isEmriId);
            ps.executeUpdate();
        }
    }

    public List<String[]> servisGecmisiniGetir(Integer musteriIdFiltresi) throws SQLException {
        StringBuilder sql = new StringBuilder("""
                SELECT sg.id, a.plaka, CONCAT(a.marka, ' ', a.model) AS arac_bilgi,
                       COALESCE(CONCAT(p.ad, ' ', p.soyad, ' [', COALESCE(p.uzmanlik_alani, 'Genel'), ']'), 'Belirtilmemiş') AS usta_bilgi,
                       sg.islem_ozeti, sg.toplam_ucret, sg.tamamlanma_tarihi
                FROM servis_gecmisi sg
                JOIN araclar a ON sg.arac_id = a.id
                LEFT JOIN is_emirleri ie ON sg.is_emri_id = ie.id
                LEFT JOIN kullanicilar p ON ie.personel_id = p.id
                """);
        if (musteriIdFiltresi != null) {
            sql.append(" WHERE a.musteri_id = ? ");
        }
        sql.append(" ORDER BY sg.tamamlanma_tarihi DESC");

        List<String[]> liste = new ArrayList<>();
        Connection conn = DBConnection.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            if (musteriIdFiltresi != null) {
                ps.setInt(1, musteriIdFiltresi);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    liste.add(new String[]{
                            String.valueOf(rs.getInt("id")),
                            rs.getString("plaka"),
                            rs.getString("arac_bilgi"),
                            rs.getString("usta_bilgi"),
                            rs.getString("islem_ozeti"),
                            String.format("%.2f TL", rs.getDouble("toplam_ucret")),
                            rs.getTimestamp("tamamlanma_tarihi").toString()
                    });
                }
            }
        }
        return liste;
    }

    public List<String[]> aylikYillikOzetGetir(Integer yilFiltresi) throws SQLException {
        StringBuilder sql = new StringBuilder("""
                SELECT DATE_FORMAT(ie.olusturma_tarihi, '%Y-%m') AS donem,
                       COUNT(*) AS toplam_islem,
                       SUM(CASE WHEN ie.durum IN ('TAMAMLANDI', 'TESLIM_EDILDI') THEN 1 ELSE 0 END) AS tamamlanan_adet,
                       COALESCE(SUM(CASE WHEN ie.durum IN ('TAMAMLANDI', 'TESLIM_EDILDI') THEN ie.nihai_ucret ELSE 0 END), 0) AS kesinlesen_ciro,
                       COALESCE(SUM(CASE WHEN ie.durum IN ('BEKLIYOR', 'ISLEME_ALINDI', 'BAKIM_DEVAM_EDIYOR') THEN ie.nihai_ucret ELSE 0 END), 0) AS bekleyen_tutar,
                       COALESCE(AVG(CASE WHEN ie.durum IN ('TAMAMLANDI', 'TESLIM_EDILDI') THEN ie.nihai_ucret END), 0) AS ortalama_tutar
                FROM is_emirleri ie
                """);
        if (yilFiltresi != null) {
            sql.append(" WHERE YEAR(ie.olusturma_tarihi) = ? ");
        }
        sql.append(" GROUP BY DATE_FORMAT(ie.olusturma_tarihi, '%Y-%m') ORDER BY donem DESC");

        List<String[]> liste = new ArrayList<>();
        Connection conn = DBConnection.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            if (yilFiltresi != null) {
                ps.setInt(1, yilFiltresi);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    liste.add(new String[]{
                            rs.getString("donem"),
                            String.valueOf(rs.getInt("toplam_islem")),
                            String.valueOf(rs.getInt("tamamlanan_adet")),
                            String.format("%.2f TL", rs.getDouble("kesinlesen_ciro")),
                            String.format("%.2f TL", rs.getDouble("bekleyen_tutar")),
                            String.format("%.2f TL", rs.getDouble("ortalama_tutar"))
                    });
                }
            }
        }
        return liste;
    }

    public List<String[]> detayliIslemDokumuGetir(Integer yil, Integer ay, String durumFiltresi) throws SQLException {
        StringBuilder sql = new StringBuilder("""
                SELECT ie.id,
                       DATE_FORMAT(ie.olusturma_tarihi, '%Y-%m-%d %H:%i') AS tarih,
                       a.plaka,
                       CONCAT(a.marka, ' ', a.model, ' (', a.arac_tipi, ')') AS arac_bilgi,
                       CONCAT(m.ad, ' ', m.soyad) AS musteri_ad,
                       m.telefon AS musteri_tel,
                       CONCAT(p.ad, ' ', p.soyad, ' [', COALESCE(p.uzmanlik_alani, 'Genel'), ']') AS personel_ad,
                       ie.yapilacak_islemler,
                       ie.durum,
                       ie.nihai_ucret,
                       COALESCE(ie.aciklama, '-') AS aciklama
                FROM is_emirleri ie
                JOIN araclar a ON ie.arac_id = a.id
                JOIN kullanicilar m ON a.musteri_id = m.id
                JOIN kullanicilar p ON ie.personel_id = p.id
                WHERE 1=1
                """);
        if (yil != null) sql.append(" AND YEAR(ie.olusturma_tarihi) = ? ");
        if (ay != null) sql.append(" AND MONTH(ie.olusturma_tarihi) = ? ");
        if (durumFiltresi != null && !"TÜMÜ".equals(durumFiltresi)) sql.append(" AND ie.durum = ? ");
        sql.append(" ORDER BY ie.olusturma_tarihi DESC, ie.id DESC");

        List<String[]> liste = new ArrayList<>();
        Connection conn = DBConnection.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            int idx = 1;
            if (yil != null) ps.setInt(idx++, yil);
            if (ay != null) ps.setInt(idx++, ay);
            if (durumFiltresi != null && !"TÜMÜ".equals(durumFiltresi)) ps.setString(idx++, durumFiltresi);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    liste.add(new String[]{
                            String.valueOf(rs.getInt("id")),
                            rs.getString("tarih"),
                            rs.getString("plaka"),
                            rs.getString("arac_bilgi"),
                            rs.getString("musteri_ad"),
                            rs.getString("musteri_tel"),
                            rs.getString("personel_ad"),
                            rs.getString("yapilacak_islemler"),
                            rs.getString("durum"),
                            String.format("%.2f TL", rs.getDouble("nihai_ucret")),
                            rs.getString("aciklama")
                    });
                }
            }
        }
        return liste;
    }

    public double[] donemKpiHesapla(Integer yil, Integer ay) throws SQLException {
        StringBuilder sql = new StringBuilder("""
                SELECT COALESCE(SUM(CASE WHEN durum IN ('TAMAMLANDI', 'TESLIM_EDILDI') THEN nihai_ucret ELSE 0 END), 0) AS ciro,
                       COALESCE(SUM(CASE WHEN durum IN ('BEKLIYOR', 'ISLEME_ALINDI', 'BAKIM_DEVAM_EDIYOR') THEN nihai_ucret ELSE 0 END), 0) AS bekleyen,
                       COUNT(*) AS toplam_adet,
                       COALESCE(AVG(nihai_ucret), 0) AS ortalama
                FROM is_emirleri
                WHERE 1=1
                """);
        if (yil != null) sql.append(" AND YEAR(olusturma_tarihi) = ? ");
        if (ay != null) sql.append(" AND MONTH(olusturma_tarihi) = ? ");

        Connection conn = DBConnection.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            int idx = 1;
            if (yil != null) ps.setInt(idx++, yil);
            if (ay != null) ps.setInt(idx++, ay);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new double[]{
                            rs.getDouble("ciro"),
                            rs.getDouble("bekleyen"),
                            rs.getInt("toplam_adet"),
                            rs.getDouble("ortalama")
                    };
                }
            }
        }
        return new double[]{0, 0, 0, 0};
    }
}
