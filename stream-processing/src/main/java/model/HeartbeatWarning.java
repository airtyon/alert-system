package model;

import enums.ChargerStatus;

public record HeartbeatWarning(String chargerId, String message, long timestamp, ChargerStatus status) {
}
