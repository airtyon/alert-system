package model;

import enums.ChargerStatus;

import java.time.LocalDateTime;

public record Warning(String user, String chargerId,
                      LocalDateTime timestamp,
                      int temperature,
                      int voltage,
                      int current,
                      String errorCode,
                      ChargerStatus status) {

    @Override
    public String toString() {
        return "Warning{" +
                "user='" + user + '\'' +
                ", chargerId='" + chargerId + '\'' +
                ", timestamp=" + timestamp +
                ", temperature=" + temperature +
                ", voltage=" + voltage +
                ", current=" + current +
                ", errorCode='" + errorCode + '\'' +
                ", status=" + status +
                '}';
    }
}
