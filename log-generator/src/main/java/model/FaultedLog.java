package model;

import static enums.ChargerStatus.FAULTED;

public final class FaultedLog extends ChargerLog {
    public FaultedLog(String chargerId) {
        super(chargerId);
        logStatus = "FAULTED";
        setStatus(FAULTED);
    }
}
