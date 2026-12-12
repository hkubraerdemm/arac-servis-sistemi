package com.klu.servis.model;

import java.time.LocalDate;
import java.time.LocalTime;

public class Randevu {
    private int id;
    private int musteriId;
    private String musteriAdSoyad;
    private int aracId;
    private String aracPlaka;
    private String aracBilgisi;
    private int servisTuruId;
    private String servisTuruAdi;
    private double tabanUcret;
    private LocalDate randevuTarihi;
    private LocalTime randevuSaati;
    private String aciklama;
    private String durum;

    public Randevu(int id, int musteriId, String musteriAdSoyad, int aracId, String aracPlaka,
                   String aracBilgisi, int servisTuruId, String servisTuruAdi, double tabanUcret,
                   LocalDate randevuTarihi, LocalTime randevuSaati, String aciklama, String durum) {
        this.id = id;
        this.musteriId = musteriId;
        this.musteriAdSoyad = musteriAdSoyad;
        this.aracId = aracId;
        this.aracPlaka = aracPlaka;
        this.aracBilgisi = aracBilgisi;
        this.servisTuruId = servisTuruId;
        this.servisTuruAdi = servisTuruAdi;
        this.tabanUcret = tabanUcret;
        this.randevuTarihi = randevuTarihi;
        this.randevuSaati = randevuSaati;
        this.aciklama = aciklama;
        this.durum = durum;
    }

    public int getId() { return id; }
    public int getMusteriId() { return musteriId; }
    public String getMusteriAdSoyad() { return musteriAdSoyad; }
    public int getAracId() { return aracId; }
    public String getAracPlaka() { return aracPlaka; }
    public String getAracBilgisi() { return aracBilgisi; }
    public int getServisTuruId() { return servisTuruId; }
    public String getServisTuruAdi() { return servisTuruAdi; }
    public double getTabanUcret() { return tabanUcret; }
    public LocalDate getRandevuTarihi() { return randevuTarihi; }
    public LocalTime getRandevuSaati() { return randevuSaati; }
    public String getAciklama() { return aciklama; }
    public String getDurum() { return durum; }
}
