package com.klu.servis.model;

import com.klu.servis.pattern.observer.IsEmriObserver;
import com.klu.servis.pattern.state.*;

import java.util.ArrayList;
import java.util.List;

public class IsEmri {
    private int id;
    private int aracId;
    private String plaka;
    private String personelAdSoyad;
    private String yapilacakIslemler;
    private String aciklama;
    private double toplamUcret;
    private IsEmriDurumu durum;
    private final List<IsEmriObserver> observers = new ArrayList<>();

    public IsEmri(int id, int aracId, String plaka, String yapilacakIslemler, double toplamUcret) {
        this.id = id;
        this.aracId = aracId;
        this.plaka = plaka;
        this.yapilacakIslemler = yapilacakIslemler;
        this.toplamUcret = toplamUcret;
        this.durum = new BekliyorState();
    }

    public void observerEkle(IsEmriObserver observer) {
        observers.add(observer);
    }

    public void sonrakiAsamayaGec() {
        durum.ilerlet(this);
    }

    public void iptalEt() {
        durum.iptalEt(this);
    }

    public void setDurum(IsEmriDurumu yeniDurum) {
        String eski = this.durum.getGorunenAd();
        this.durum = yeniDurum;
        for (IsEmriObserver observer : observers) {
            observer.durumDegisti(this, eski, yeniDurum.getGorunenAd());
        }
    }

    // Veritabanından okunan durum kodunu ilgili State nesnesine çevirir
    public void veritabanindanDurumYukle(String durumKodu) {
        this.durum = switch (durumKodu) {
            case "ISLEME_ALINDI" -> new IslemeAlindiState();
            case "BAKIM_DEVAM_EDIYOR" -> new BakimDevamEdiyorState();
            case "TAMAMLANDI" -> new TamamlandiState();
            case "TESLIM_EDILDI" -> new TeslimEdildiState();
            case "IPTAL_EDILDI" -> new IptalEdildiState();
            default -> new BekliyorState();
        };
    }

    public int getId() { return id; }
    public int getAracId() { return aracId; }
    public String getPlaka() { return plaka; }
    public String getPersonelAdSoyad() { return personelAdSoyad; }
    public void setPersonelAdSoyad(String personelAdSoyad) { this.personelAdSoyad = personelAdSoyad; }
    public String getYapilacakIslemler() { return yapilacakIslemler; }
    public String getAciklama() { return aciklama; }
    public void setAciklama(String aciklama) { this.aciklama = aciklama; }
    public double getToplamUcret() { return toplamUcret; }
    public IsEmriDurumu getDurum() { return durum; }
}
