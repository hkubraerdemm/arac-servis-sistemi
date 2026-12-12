package com.klu.servis.model;

public class TicariArac extends Arac {
    public TicariArac(int id, int musteriId, String plaka, String marka, String model, int modelYili, int kilometre) {
        super(id, musteriId, plaka, marka, model, modelYili, kilometre);
    }

    @Override
    public double getBakimKatsayisi() {
        return 1.35;
    }

    @Override
    public String getAracTipiAdi() {
        return "Ticari Araç";
    }
}
