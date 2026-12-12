package com.klu.servis.dao;

import com.klu.servis.config.DBConnection;
import com.klu.servis.model.Kullanici;
import com.klu.servis.pattern.factory.KullaniciFactory;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class KullaniciDao {

    public static String sha256(String metin) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashBytes = digest.digest(metin.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder();
            for (byte b : hashBytes) {
                hex.append(String.format("%02x", b));
            }
            return hex.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 algoritması bulunamadı.", e);
        }
    }

    public Kullanici girisYap(String email, String sifre) throws SQLException {
        String sql = "SELECT * FROM kullanicilar WHERE LOWER(email) = LOWER(?)";
        Connection conn = DBConnection.getInstance().getConnection();

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email.trim());

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String kayitliSifre = rs.getString("sifre");
                    String girilenHash = sha256(sifre);

                    boolean hashEslesmesi = kayitliSifre.equalsIgnoreCase(girilenHash);
                    boolean eskiDuzMetinEslesmesi = kayitliSifre.equals(sifre);

                    if (hashEslesmesi || eskiDuzMetinEslesmesi) {
                        int id = rs.getInt("id");
                        // Eski düz metin şifre varsa giriş anında otomatik SHA-256'ya yükselt
                        if (eskiDuzMetinEslesmesi && !hashEslesmesi) {
                            try (PreparedStatement up = conn.prepareStatement("UPDATE kullanicilar SET sifre = ? WHERE id = ?")) {
                                up.setString(1, girilenHash);
                                up.setInt(2, id);
                                up.executeUpdate();
                            }
                        }

                        return KullaniciFactory.kullaniciOlustur(
                                rs.getString("rol"),
                                id,
                                rs.getString("ad"),
                                rs.getString("soyad"),
                                rs.getString("email"),
                                rs.getString("telefon"),
                                rs.getString("uzmanlik_alani")
                        );
                    }
                }
            }
        }
        return null;
    }

    public boolean musteriKaydet(String ad, String soyad, String email, String telefon, String sifre) throws SQLException {
        String sql = "INSERT INTO kullanicilar (ad, soyad, email, telefon, sifre, rol) VALUES (?, ?, ?, ?, ?, 'MUSTERI')";
        Connection conn = DBConnection.getInstance().getConnection();

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, ad.trim());
            ps.setString(2, soyad.trim());
            ps.setString(3, email.trim());
            ps.setString(4, telefon.trim());
            ps.setString(5, sha256(sifre));
            return ps.executeUpdate() > 0;
        }
    }

    public boolean profilGuncelle(int id, String email, String telefon) throws SQLException {
        String sql = "UPDATE kullanicilar SET email = ?, telefon = ? WHERE id = ?";
        Connection conn = DBConnection.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email.trim());
            ps.setString(2, telefon.trim());
            ps.setInt(3, id);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean kullaniciEkle(String ad, String soyad, String email, String telefon, String sifre, String rol, String uzmanlik) throws SQLException {
        String sql = "INSERT INTO kullanicilar (ad, soyad, email, telefon, sifre, rol, uzmanlik_alani) VALUES (?, ?, ?, ?, ?, ?, ?)";
        Connection conn = DBConnection.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, ad.trim());
            ps.setString(2, soyad.trim());
            ps.setString(3, email.trim());
            ps.setString(4, telefon.trim());
            ps.setString(5, sha256(sifre));
            ps.setString(6, rol);
            ps.setString(7, (uzmanlik == null || uzmanlik.isBlank()) ? null : uzmanlik.trim());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean kullaniciDetayGuncelle(int id, String ad, String soyad, String email, String telefon, String rol, String uzmanlik) throws SQLException {
        String sql = "UPDATE kullanicilar SET ad = ?, soyad = ?, email = ?, telefon = ?, rol = ?, uzmanlik_alani = ? WHERE id = ?";
        Connection conn = DBConnection.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, ad.trim());
            ps.setString(2, soyad.trim());
            ps.setString(3, email.trim());
            ps.setString(4, telefon.trim());
            ps.setString(5, rol);
            ps.setString(6, (uzmanlik == null || uzmanlik.isBlank() || "-".equals(uzmanlik.trim())) ? null : uzmanlik.trim());
            ps.setInt(7, id);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean kullaniciSil(int id) throws SQLException {
        String sql = "DELETE FROM kullanicilar WHERE id = ?";
        Connection conn = DBConnection.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    public List<String[]> roleGoreKullanicilariGetir(String rolFiltresi) throws SQLException {
        boolean tumu = (rolFiltresi == null || "TÜMÜ".equalsIgnoreCase(rolFiltresi));
        String sql = tumu
                ? "SELECT id, ad, soyad, email, telefon, rol, uzmanlik_alani FROM kullanicilar ORDER BY id DESC"
                : "SELECT id, ad, soyad, email, telefon, rol, uzmanlik_alani FROM kullanicilar WHERE rol = ? ORDER BY id DESC";

        List<String[]> liste = new ArrayList<>();
        Connection conn = DBConnection.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            if (!tumu) {
                ps.setString(1, rolFiltresi);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    liste.add(new String[]{
                            String.valueOf(rs.getInt("id")),
                            rs.getString("ad"),
                            rs.getString("soyad"),
                            rs.getString("email"),
                            rs.getString("telefon"),
                            rs.getString("rol"),
                            rs.getString("uzmanlik_alani") != null ? rs.getString("uzmanlik_alani") : "-"
                    });
                }
            }
        }
        return liste;
    }

    public boolean emailVeTelefonDogrula(String email, String telefon) throws SQLException {
        String sql = "SELECT id FROM kullanicilar WHERE LOWER(email) = LOWER(?) AND TRIM(telefon) = TRIM(?)";
        Connection conn = DBConnection.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email.trim());
            ps.setString(2, telefon.trim());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public boolean sifreSifirla(String email, String telefon, String yeniSifre) throws SQLException {
        String sql = "UPDATE kullanicilar SET sifre = ? WHERE LOWER(email) = LOWER(?) AND TRIM(telefon) = TRIM(?)";
        Connection conn = DBConnection.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, sha256(yeniSifre.trim()));
            ps.setString(2, email.trim());
            ps.setString(3, telefon.trim());
            return ps.executeUpdate() > 0;
        }
    }
}
