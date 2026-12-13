package com.klu.servis.pattern.factory;

import com.klu.servis.model.Arac;
import com.klu.servis.model.BinekArac;
import com.klu.servis.model.TicariArac;

public class AracFactory {

    public static Arac aracOlustur(String aracTipi, int id, int musteriId, String plaka,
                                   String marka, String model, int modelYili, int kilometre) {
        if ("TICARI".equalsIgnoreCase(aracTipi)) {
            return new TicariArac(id, musteriId, plaka, marka, model, modelYili, kilometre);
        }
        return new BinekArac(id, musteriId, plaka, marka, model, modelYili, kilometre);
    }
}
