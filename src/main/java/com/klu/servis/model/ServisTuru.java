package com.klu.servis.model;

public class ServisTuru {
    private int id;
    private String ad;
    private String aciklama;
    private double tabanUcret;

    public ServisTuru(int id, String ad, String aciklama, double tabanUcret) {
        this.id = id;
        this.ad = ad;
        this.aciklama = aciklama;
        this.tabanUcret = tabanUcret;
    }

    public int getId() { return id; }
    public String getAd() { return ad; }
    public String getAciklama() { return aciklama; }
    public double getTabanUcret() { return tabanUcret; }

    @Override
    public String toString() {
        return ad + " (" + String.format("%.2f", tabanUcret) + " TL)";
    }
}

