package com.klu.servis.pattern.strategy;

import com.klu.servis.model.Arac;

public class AgirBakimStrategy implements UcretHesaplamaStrategy {
    @Override
    public double hesapla(double tabanUcret, Arac arac) {
        return (tabanUcret * 1.25) * arac.getBakimKatsayisi();
    }

    @Override
    public String getStratejiAdi() {
        return "Ağır Bakım / Onarım Tarifesi (+%25)";
    }
}
