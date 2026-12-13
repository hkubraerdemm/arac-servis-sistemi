package com.klu.servis.pattern.strategy;

import com.klu.servis.model.Arac;

public interface UcretHesaplamaStrategy {
    double hesapla(double tabanUcret, Arac arac);
    String getStratejiAdi();
}

