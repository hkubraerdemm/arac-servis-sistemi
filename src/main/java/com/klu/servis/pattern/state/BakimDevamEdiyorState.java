package com.klu.servis.pattern.state;

import com.klu.servis.model.IsEmri;

public class BakimDevamEdiyorState implements IsEmriDurumu {
    @Override
    public void ilerlet(IsEmri isEmri) {
        isEmri.setDurum(new TamamlandiState());
    }

    @Override
    public void iptalEt(IsEmri isEmri) {
        isEmri.setDurum(new IptalEdildiState());
    }

    @Override
    public String getDurumKodu() { return "BAKIM_DEVAM_EDIYOR"; }

    @Override
    public String getGorunenAd() { return "Bakım/Onarım Devam Ediyor"; }
}
