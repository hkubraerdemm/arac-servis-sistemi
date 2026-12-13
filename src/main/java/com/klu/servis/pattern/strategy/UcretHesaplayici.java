package com.klu.servis.pattern.strategy;

import com.klu.servis.model.Arac;

public class UcretHesaplayici {
    private UcretHesaplamaStrategy strategy;

    public UcretHesaplayici(UcretHesaplamaStrategy strategy) {
        this.strategy = strategy;
    }

    public void setStrategy(UcretHesaplamaStrategy strategy) {
        this.strategy = strategy;
    }

    public double tutarHesapla(double tabanUcret, Arac arac) {
        return strategy.hesapla(tabanUcret, arac);
    }
}
