package com.klu.servis.dao;

import com.klu.servis.config.DBConnection;
import com.klu.servis.model.Arac;
import com.klu.servis.pattern.factory.AracFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AracDao {

    public boolean aracEkle(int musteriId, String plaka, String marka, String model, int yil, int km, String aracTipi) throws SQLException {
        String sql = "INSERT INTO araclar (musteri_id, plaka, marka, model, model_yili, kilometre, arac_tipi) VALUES (?, ?, ?, ?, ?, ?, ?)";
        Connection conn = DBConnection.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, musteriId);
            ps.setString(2, plaka.trim().toUpperCase());
            ps.setString(3, marka.trim());
            ps.setString(4, model.trim());
            ps.setInt(5, yil);
            ps.setInt(6, km);
            ps.setString(7, aracTipi);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean aracGuncelle(int aracId, String plaka, String marka, String model, int yil, int km, String aracTipi) throws SQLException {
        String sql = "UPDATE araclar SET plaka = ?, marka = ?, model = ?, model_yili = ?, kilometre = ?, arac_tipi = ? WHERE id = ?";
        Connection conn = DBConnection.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, plaka.trim().toUpperCase());
            ps.setString(2, marka.trim());
            ps.setString(3, model.trim());
            ps.setInt(4, yil);
            ps.setInt(5, km);
            ps.setString(6, aracTipi);
            ps.setInt(7, aracId);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean aracSil(int aracId) throws SQLException {
        String sql = "DELETE FROM araclar WHERE id = ?";
        Connection conn = DBConnection.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, aracId);
            return ps.executeUpdate() > 0;
        }
    }

    public List<Arac> musteriAraclariniGetir(int musteriId) throws SQLException {
        String sql = "SELECT * FROM araclar WHERE musteri_id = ? ORDER BY id DESC";
        List<Arac> araclar = new ArrayList<>();
        Connection conn = DBConnection.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, musteriId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    araclar.add(satirdanAracOlustur(rs));
                }
            }
        }
        return araclar;
    }

    public Arac idIleAracGetir(int aracId) throws SQLException {
        String sql = "SELECT * FROM araclar WHERE id = ?";
        Connection conn = DBConnection.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, aracId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return satirdanAracOlustur(rs);
                }
            }
        }
        return null;
    }

    public List<String[]> musteriVeAracAra(String aramaMetni) throws SQLException {
        String sql = """
                SELECT a.id, a.plaka, a.marka, a.model, a.model_yili, a.kilometre, a.arac_tipi,
                       k.ad, k.soyad, k.telefon
                FROM araclar a
                JOIN kullanicilar k ON a.musteri_id = k.id
                WHERE a.plaka LIKE ? OR k.ad LIKE ? OR k.soyad LIKE ? OR k.telefon LIKE ?
                ORDER BY a.id DESC
                """;
        List<String[]> sonuc = new ArrayList<>();
        String filtre = "%" + aramaMetni.trim() + "%";
        Connection conn = DBConnection.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, filtre);
            ps.setString(2, filtre);
            ps.setString(3, filtre);
            ps.setString(4, filtre);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    sonuc.add(new String[]{
                            String.valueOf(rs.getInt("id")),
                            rs.getString("plaka"),
                            rs.getString("marka") + " " + rs.getString("model") + " (" + rs.getInt("model_yili") + ")",
                            rs.getInt("kilometre") + " km",
                            rs.getString("arac_tipi"),
                            rs.getString("ad") + " " + rs.getString("soyad"),
                            rs.getString("telefon")
                    });
                }
            }
        }
        return sonuc;
    }

    public boolean kilometreGuncelle(int aracId, int yeniKm) throws SQLException {
        String sql = "UPDATE araclar SET kilometre = ? WHERE id = ?";
        Connection conn = DBConnection.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, yeniKm);
            ps.setInt(2, aracId);
            return ps.executeUpdate() > 0;
        }
    }

    private Arac satirdanAracOlustur(ResultSet rs) throws SQLException {
        return AracFactory.aracOlustur(
                rs.getString("arac_tipi"),
                rs.getInt("id"),
                rs.getInt("musteri_id"),
                rs.getString("plaka"),
                rs.getString("marka"),
                rs.getString("model"),
                rs.getInt("model_yili"),
                rs.getInt("kilometre")
        );
    }
}
