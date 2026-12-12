package com.klu.servis.model;

import java.util.List;

public class Yonetici extends Kullanici {
    public Yonetici(int id, String ad, String soyad, String email, String telefon) {
        super(id, ad, soyad, email, telefon, "YONETICI");
    }

    @Override
    public List<String> getYetkiliMenuler() {
        return List.of("Personel Yönetimi", "Servis Türleri & Fiyatlar", "Tüm Randevu ve İş Emirleri", "Servis Yoğunluk Özeti");
    }

    @Override
    public String getRolBasligi() {
        return "Yönetici Paneli";
    }
}

