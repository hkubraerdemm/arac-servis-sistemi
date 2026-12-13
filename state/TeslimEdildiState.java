package com.klu.servis.pattern.state;

import com.klu.servis.model.IsEmri;

public class TeslimEdildiState implements IsEmriDurumu {
    @Override
    public void ilerlet(IsEmri isEmri) {
        throw new IllegalStateException("Teslim edilmiş bir iş emri tekrar ilerletilemez!");
    }

    @Override
    public void iptalEt(IsEmri isEmri) {
        throw new IllegalStateException("Teslim edilmiş bir iş emri iptal edilemez!");
    }

    @Override
    public String getDurumKodu() { return "TESLIM_EDILDI"; }

    @Override
    public String getGorunenAd() { return "Teslim Edildi"; }
}

