package com.klu.servis.pattern.state;

import com.klu.servis.model.IsEmri;

public class IptalEdildiState implements IsEmriDurumu {
    @Override
    public void ilerlet(IsEmri isEmri) {
        throw new IllegalStateException("İptal edilmiş bir iş emri ilerletilemez!");
    }

    @Override
    public void iptalEt(IsEmri isEmri) {
        throw new IllegalStateException("Bu iş emri zaten iptal edilmiş!");
    }

    @Override
    public String getDurumKodu() { return "IPTAL_EDILDI"; }

    @Override
    public String getGorunenAd() { return "İptal Edildi"; }
}
