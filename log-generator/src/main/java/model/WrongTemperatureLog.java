package model;

public final class WrongTemperatureLog extends ChargerLog {
    public WrongTemperatureLog(String chargerId) {
        super(chargerId);
    }

    @Override
    public void setTemperature(int temperature) {
        super.setTemperature(random.nextInt(50, 100));
    }

    @Override
    public String toString() {
        return "Wrong Temperature -> " + super.toString();
    }
}
