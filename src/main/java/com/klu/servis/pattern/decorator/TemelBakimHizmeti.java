package com.klu.servis.pattern.decorator;

public class TemelBakimHizmeti implements BakimHizmeti {
    private final String ad;
    private final double tabanMaliyet;

    public TemelBakimHizmeti(String ad, double tabanMaliyet) {
        this.ad = ad;
        this.tabanMaliyet = tabanMaliyet;
    }

    @Override
    public String getAciklama() {
        return ad;
    }

    @Override
    public double getMaliyet() {
        return tabanMaliyet;
    }
}
