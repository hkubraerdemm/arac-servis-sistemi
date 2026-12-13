package com.klu.servis.pattern.state;

import com.klu.servis.model.IsEmri;

public class BekliyorState implements IsEmriDurumu {
    @Override
    public void ilerlet(IsEmri isEmri) {
        isEmri.setDurum(new IslemeAlindiState());
    }

    @Override
    public void iptalEt(IsEmri isEmri) {
        isEmri.setDurum(new IptalEdildiState());
    }

    @Override
    public String getDurumKodu() { return "BEKLIYOR"; }

    @Override
    public String getGorunenAd() { return "Bekliyor"; }
}
