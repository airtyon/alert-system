package model;

public final class WrongTemperatureLog extends ChargerLog {
    public WrongTemperatureLog(String chargerId) {
        super(chargerId);
        logStatus = "WRONG TEMPERATURE";
    }

    @Override
    public void setTemperature(int temperature) {
        super.setTemperature(random.nextInt(50, 100));
    }
}
