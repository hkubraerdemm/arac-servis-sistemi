package com.klu.servis.pattern.factory;

import com.klu.servis.model.*;

public class KullaniciFactory {
    public static Kullanici kullaniciOlustur(String rol, int id, String ad, String soyad,
                                             String email, String telefon, String uzmanlikAlani) {
        return switch (rol.toUpperCase()) {
            case "MUSTERI" -> new Musteri(id, ad, soyad, email, telefon);
            case "SERVIS_PERSONELI" -> new ServisPersoneli(id, ad, soyad, email, telefon, uzmanlikAlani);
            case "YONETICI" -> new Yonetici(id, ad, soyad, email, telefon);
            default -> throw new IllegalArgumentException("Tanımsız kullanıcı rolü: " + rol);
        };
    }
}
