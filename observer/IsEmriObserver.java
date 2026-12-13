package com.klu.servis.pattern.observer;

import com.klu.servis.model.IsEmri;

public interface IsEmriObserver {
    void durumDegisti(IsEmri isEmri, String eskiDurum, String yeniDurum);
}
