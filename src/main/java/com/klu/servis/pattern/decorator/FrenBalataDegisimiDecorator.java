package com.klu.servis.pattern.decorator;

public class FrenBalataDegisimiDecorator extends HizmetDecorator {
    public FrenBalataDegisimiDecorator(BakimHizmeti sarmalananHizmet) {
        super(sarmalananHizmet);
    }

    @Override
    public String getAciklama() {
        return super.getAciklama() + " + Ön/Arka Fren Balatası";
    }

    @Override
    public double getMaliyet() {
        return super.getMaliyet() + 2100.0;
    }
}
