package model;

import enums.ChargerStatus;

import java.time.LocalDateTime;

public class ChargerLog {
    private String chargerId;
    private LocalDateTime timestamp;
    private int temperature;
    private int voltage;
    private int current;
    private String errorCode;
    private ChargerStatus status;

    private String logStatus;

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

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    public void setTemperature(int temperature) {
        this.temperature = temperature;
    }

    public void setVoltage(int voltage) {
        this.voltage = voltage;
    }

    public void setCurrent(int current) {
        this.current = current;
    }

    public void setErrorCode(String errorCode) {
        this.errorCode = errorCode;
    }

    public void setStatus(ChargerStatus status) {
        this.status = status;
    }

    public String getLogStatus() {
        return logStatus;
    }

    @Override
    public String toString() {
        return logStatus + " -> ChargerLog{" +
                "chargerId='" + chargerId + '\'' +
                ", timestamp=" + timestamp +
                ", temperature=" + temperature +
                ", voltage=" + voltage +
                ", current=" + current +
                ", errorCode='" + errorCode + '\'' +
                ", status=" + status +
                '}';
    }
}
