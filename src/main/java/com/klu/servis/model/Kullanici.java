package com.klu.servis.model;

import java.util.List;

public abstract class Kullanici {
    protected int id;
    protected String ad;
    protected String soyad;
    protected String email;
    protected String telefon;
    protected String rol;

    public Kullanici(int id, String ad, String soyad, String email, String telefon, String rol) {
        this.id = id;
        this.ad = ad;
        this.soyad = soyad;
        this.email = email;
        this.telefon = telefon;
        this.rol = rol;
    }

    public abstract List<String> getYetkiliMenuler();
    public abstract String getRolBasligi();

    public String getTamAd() { return ad + " " + soyad; }
    public int getId() { return id; }
    public String getEmail() { return email; }
    public String getTelefon() { return telefon; }
    public String getRol() { return rol; }
}
