package com.klu.servis.model;

import java.util.List;

public class ServisPersoneli extends Kullanici {
    private String uzmanlikAlani;

    public ServisPersoneli(int id, String ad, String soyad, String email, String telefon, String uzmanlikAlani) {
        super(id, ad, soyad, email, telefon, "SERVIS_PERSONELI");
        this.uzmanlikAlani = uzmanlikAlani;
    }

    @Override
    public List<String> getYetkiliMenuler() {
        return List.of("Müşteri & Araç Arama", "Randevu Yönetimi", "İş Emirleri", "Servis Geçmişi Sorgula");
    }

    @Override
    public String getRolBasligi() {
        return "Servis Personeli Paneli (" + (uzmanlikAlani != null ? uzmanlikAlani : "Genel") + ")";
    }
}
