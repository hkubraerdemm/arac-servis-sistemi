package com.klu.servis.pattern.decorator;

public abstract class HizmetDecorator implements BakimHizmeti {
    protected final BakimHizmeti sarmalananHizmet;

    public HizmetDecorator(BakimHizmeti sarmalananHizmet) {
        this.sarmalananHizmet = sarmalananHizmet;
    }

    @Override
    public String getAciklama() {
        return sarmalananHizmet.getAciklama();
    }

    @Override
    public double getMaliyet() {
        return sarmalananHizmet.getMaliyet();
    }
}
