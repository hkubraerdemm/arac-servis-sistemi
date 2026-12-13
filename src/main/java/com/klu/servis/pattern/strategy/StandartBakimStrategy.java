package com.klu.servis.pattern.strategy;

import com.klu.servis.model.Arac;

public class StandartBakimStrategy implements UcretHesaplamaStrategy {
    @Override
    public double hesapla(double tabanUcret, Arac arac) {
        return tabanUcret * arac.getBakimKatsayisi();
    }

    @Override
    public String getStratejiAdi() {
        return "Standart Bakım Tarifesi";
    }
}
