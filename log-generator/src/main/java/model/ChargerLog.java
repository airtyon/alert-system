package model;

import enums.ChargerStatus;

import java.time.LocalDateTime;
import java.util.Random;

import static enums.ChargerStatus.AVAILABLE;
import static java.time.LocalDateTime.now;

public class ChargerLog {
    private final String chargerId;
    private LocalDateTime timestamp;
    private int temperature;
    private int voltage;
    private int current;
    private String errorCode;
    private ChargerStatus status;
    protected final Random random;

    protected String logStatus = "HEALTHY";

    public ChargerLog(String chargerId) {
        random = new Random();
        this.chargerId = chargerId;
        this.timestamp = now();
        this.temperature = random.nextInt(30, 50);
        this.voltage = random.nextInt(50, 100);
        this.current = random.nextInt(150, 200);
        this.errorCode = "000";
        this.status = AVAILABLE;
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
