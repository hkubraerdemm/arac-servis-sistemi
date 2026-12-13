package com.klu.servis.pattern.state;

import com.klu.servis.model.IsEmri;

public interface IsEmriDurumu {
    void ilerlet(IsEmri isEmri);
    void iptalEt(IsEmri isEmri);
    String getDurumKodu();
    String getGorunenAd();
}
