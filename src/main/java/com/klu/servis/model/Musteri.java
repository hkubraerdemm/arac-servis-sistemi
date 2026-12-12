package com.klu.servis.model;

import java.util.List;

public class Musteri extends Kullanici {
    public Musteri(int id, String ad, String soyad, String email, String telefon) {
        super(id, ad, soyad, email, telefon, "MUSTERI");
    }

    @Override
    public List<String> getYetkiliMenuler() {
        return List.of("Araçlarım", "Randevu Al", "Randevularım & İş Emri Takibi", "Bakım Geçmişi");
    }

    @Override
    public String getRolBasligi() {
        return "Müşteri Paneli";
    }
}
