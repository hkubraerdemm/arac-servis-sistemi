package com.klu.servis.pattern.decorator;

public class YagFiltreDegisimiDecorator extends HizmetDecorator {
    public YagFiltreDegisimiDecorator(BakimHizmeti sarmalananHizmet) {
        super(sarmalananHizmet);
    }

    @Override
    public String getAciklama() {
        return super.getAciklama() + " + Motor Yağı ve Filtre Seti";
    }

    @Override
    public double getMaliyet() {
        return super.getMaliyet() + 1450.0;
    }
}
