package com.klu.servis.dao;

import com.klu.servis.config.DBConnection;
import com.klu.servis.model.ServisTuru;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ServisTuruDao {

    public List<ServisTuru> tumServisTurleriniGetir() throws SQLException {
        String sql = "SELECT * FROM servis_turleri ORDER BY id ASC";
        List<ServisTuru> liste = new ArrayList<>();
        Connection conn = DBConnection.getInstance().getConnection();
        try (Statement st = conn.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                liste.add(new ServisTuru(
                        rs.getInt("id"),
                        rs.getString("ad"),
                        rs.getString("aciklama"),
                        rs.getDouble("taban_ucret")
                ));
            }
        }
        return liste;
    }

    public boolean servisTuruEkle(String ad, String aciklama, double tabanUcret) throws SQLException {
        String sql = "INSERT INTO servis_turleri (ad, aciklama, taban_ucret) VALUES (?, ?, ?)";
        Connection conn = DBConnection.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, ad.trim());
            ps.setString(2, aciklama.trim());
            ps.setDouble(3, tabanUcret);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean servisTuruGuncelle(int id, String ad, String aciklama, double tabanUcret) throws SQLException {
        String sql = "UPDATE servis_turleri SET ad = ?, aciklama = ?, taban_ucret = ? WHERE id = ?";
        Connection conn = DBConnection.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, ad.trim());
            ps.setString(2, aciklama.trim());
            ps.setDouble(3, tabanUcret);
            ps.setInt(4, id);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean servisTuruSil(int id) throws SQLException {
        String sql = "DELETE FROM servis_turleri WHERE id = ?";
        Connection conn = DBConnection.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }
}
