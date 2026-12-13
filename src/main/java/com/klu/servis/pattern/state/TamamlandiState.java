package com.klu.servis.pattern.state;

import com.klu.servis.model.IsEmri;

public class TamamlandiState implements IsEmriDurumu {
    @Override
    public void ilerlet(IsEmri isEmri) {
        isEmri.setDurum(new TeslimEdildiState());
    }

    @Override
    public void iptalEt(IsEmri isEmri) {
        throw new IllegalStateException("Tamamlanmış bir iş emri iptal edilemez!");
    }

    @Override
    public String getDurumKodu() { return "TAMAMLANDI"; }

    @Override
    public String getGorunenAd() { return "Tamamlandı"; }
}
