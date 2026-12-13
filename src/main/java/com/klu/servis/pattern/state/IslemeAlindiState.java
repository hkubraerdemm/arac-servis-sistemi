package com.klu.servis.pattern.state;

import com.klu.servis.model.IsEmri;

public class IslemeAlindiState implements IsEmriDurumu {
    @Override
    public void ilerlet(IsEmri isEmri) {
        isEmri.setDurum(new BakimDevamEdiyorState());
    }

    @Override
    public void iptalEt(IsEmri isEmri) {
        isEmri.setDurum(new IptalEdildiState());
    }

    @Override
    public String getDurumKodu() { return "ISLEME_ALINDI"; }

    @Override
    public String getGorunenAd() { return "İşleme Alındı"; }
}
