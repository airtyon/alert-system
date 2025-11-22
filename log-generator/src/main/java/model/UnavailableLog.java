package model;

import enums.ChargerStatus;

import static enums.ChargerStatus.UNAVAILABLE;

public class UnavailableLog extends ChargerLog{
    public UnavailableLog(String chargerId) {
        super(chargerId);
    }

    @Override
    public void setStatus(ChargerStatus status) {
        super.setStatus(UNAVAILABLE);
    }
}
