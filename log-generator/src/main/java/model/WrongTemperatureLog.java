package model;

public final class WrongTemperatureLog extends ChargerLog {
    public WrongTemperatureLog(String chargerId) {
        super(chargerId);
        logStatus = "WRONG TEMPERATURE";
        setTemperature(random.nextInt(50, 100));
    }
}
