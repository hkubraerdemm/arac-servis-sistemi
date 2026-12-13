package com.klu.servis.pattern.observer;

import com.klu.servis.config.DBConnection;
import com.klu.servis.model.IsEmri;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class MusteriBildirimObserver implements IsEmriObserver {
    private static final List<String> bildirimGecmisi = new ArrayList<>();

    @Override
    public void durumDegisti(IsEmri isEmri, String eskiDurum, String yeniDurum) {
        String mesaj = "[BİLDİRİM] " + isEmri.getPlaka() + " plakalı aracınızın iş emri (#" + isEmri.getId() + ") durumu '"
                + eskiDurum + "' -> '" + yeniDurum + "' olarak güncellendi.";
        bildirimGecmisi.add(mesaj);
        System.out.println(mesaj);

        try {
            Connection conn = DBConnection.getInstance().getConnection();
            Integer musteriId = null;
            try (PreparedStatement psBul = conn.prepareStatement("SELECT musteri_id FROM araclar WHERE id = ?")) {
                psBul.setInt(1, isEmri.getAracId());
                try (ResultSet rs = psBul.executeQuery()) {
                    if (rs.next()) {
                        musteriId = rs.getInt("musteri_id");
                    }
                }
            }

            if (musteriId != null) {
                String ekleSql = "INSERT INTO bildirimler (musteri_id, is_emri_id, mesaj) VALUES (?, ?, ?)";
                try (PreparedStatement psEkle = conn.prepareStatement(ekleSql)) {
                    psEkle.setInt(1, musteriId);
                    psEkle.setInt(2, isEmri.getId());
                    psEkle.setString(3, mesaj);
                    psEkle.executeUpdate();
                }
            }
        } catch (SQLException e) {
            System.err.println("Müşteri bildirimi veritabanına kaydedilemedi: " + e.getMessage());
        }
    }

    public static List<String> getBildirimGecmisi() {
        return bildirimGecmisi;
    }

    public static List<String> getMusteriBildirimleri(int musteriId) throws SQLException {
        List<String> liste = new ArrayList<>();
        String sql = """
                SELECT DATE_FORMAT(olusturma_tarihi, '%d.%m.%Y %H:%i') AS tarih, mesaj
                FROM bildirimler
                WHERE musteri_id = ?
                ORDER BY id DESC
                """;
        Connection conn = DBConnection.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, musteriId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    liste.add("[" + rs.getString("tarih") + "] " + rs.getString("mesaj"));
                }
            }
        }
        return liste;
    }
}
