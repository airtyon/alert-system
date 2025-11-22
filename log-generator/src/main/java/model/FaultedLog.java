package model;

import enums.ChargerStatus;

import static enums.ChargerStatus.FAULTED;

public class FaultedLog extends ChargerLog {
    public FaultedLog(String chargerId) {
        super(chargerId);
    }

    @Override
    public void setStatus(ChargerStatus status) {
        super.setStatus(FAULTED);
    }
}
