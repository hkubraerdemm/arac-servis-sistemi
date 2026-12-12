package com.klu.servis.model;

public abstract class Arac {
    protected int id;
    protected int musteriId;
    protected String plaka;
    protected String marka;
    protected String model;
    protected int modelYili;
    protected int kilometre;

    public Arac(int id, int musteriId, String plaka, String marka, String model, int modelYili, int kilometre) {
        this.id = id;
        this.musteriId = musteriId;
        this.plaka = plaka;
        this.marka = marka;
        this.model = model;
        this.modelYili = modelYili;
        this.kilometre = kilometre;
    }

    public abstract double getBakimKatsayisi();
    public abstract String getAracTipiAdi();

    public int getId() { return id; }
    public int getMusteriId() { return musteriId; }
    public String getPlaka() { return plaka; }
    public String getMarka() { return marka; }
    public String getModel() { return model; }
    public int getModelYili() { return modelYili; }
    public int getKilometre() { return kilometre; }
    public String getOzet() { return plaka + " - " + marka + " " + model + " (" + modelYili + ")"; }
    @Override
    public String toString() {
        return plaka + " - " + marka + " " + model + " (" + modelYili + ") [" + getAracTipiAdi() + "]";
    }

}

