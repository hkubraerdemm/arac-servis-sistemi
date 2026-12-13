package com.klu.servis.pattern.observer;

import com.klu.servis.config.DBConnection;
import com.klu.servis.model.IsEmri;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class ServisGecmisiObserver implements IsEmriObserver {
    @Override
    public void durumDegisti(IsEmri isEmri, String eskiDurum, String yeniDurum) {
        String kod = isEmri.getDurum().getDurumKodu();
        if ("TAMAMLANDI".equals(kod) || "TESLIM_EDILDI".equals(kod)) {
            try {
                Connection conn = DBConnection.getInstance().getConnection();

                String kontrolSql = "SELECT COUNT(*) FROM servis_gecmisi WHERE is_emri_id = ?";
                try (PreparedStatement kontrolPs = conn.prepareStatement(kontrolSql)) {
                    kontrolPs.setInt(1, isEmri.getId());
                    try (ResultSet rs = kontrolPs.executeQuery()) {
                        if (rs.next() && rs.getInt(1) > 0) {
                            return;
                        }
                    }
                }

                String sql = "INSERT INTO servis_gecmisi (arac_id, is_emri_id, islem_ozeti, toplam_ucret) VALUES (?, ?, ?, ?)";
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setInt(1, isEmri.getAracId());
                    ps.setInt(2, isEmri.getId());
                    ps.setString(3, isEmri.getYapilacakIslemler());
                    ps.setDouble(4, isEmri.getToplamUcret());
                    ps.executeUpdate();
                }
            } catch (SQLException e) {
                System.err.println("Servis geçmişi otomatik kaydedilemedi: " + e.getMessage());
            }
        }
    }
}
