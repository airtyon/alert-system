package model;

import enums.ChargerStatus;

import java.time.LocalDateTime;

public class ChargerLog {
    private final String chargerId;
    private final LocalDateTime timestamp;
    private final int temperature;
    private final int voltage;
    private final int current;
    private final String errorCode;
    private final ChargerStatus status;

    public ChargerLog(String chargerId, LocalDateTime timestamp, int temperature, int voltage, int current, String errorCode, ChargerStatus status) {
        this.chargerId = chargerId;
        this.timestamp = timestamp;
        this.temperature = temperature;
        this.voltage = voltage;
        this.current = current;
        this.errorCode = errorCode;
        this.status = status;
    }

    public String getChargerId() {
        return chargerId;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public int getTemperature() {
        return temperature;
    }

    public int getVoltage() {
        return voltage;
    }

    public int getCurrent() {
        return current;
    }

    public String getErrorCode() {
        return errorCode;
    }

    public ChargerStatus getStatus() {
        return status;
    }
}
