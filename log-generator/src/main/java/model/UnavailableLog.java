package model;

import enums.ChargerStatus;

import static enums.ChargerStatus.UNAVAILABLE;

public final class UnavailableLog extends ChargerLog{
    public UnavailableLog(String chargerId) {
        super(chargerId);
        logStatus = "UNAVAILABLE";
        setStatus(UNAVAILABLE);
    }
}
