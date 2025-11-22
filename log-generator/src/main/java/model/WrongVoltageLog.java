package model;

public final class WrongVoltageLog extends ChargerLog{
    public WrongVoltageLog(String chargerId) {
        super(chargerId);
    }

    @Override
    public void setVoltage(int voltage) {
        super.setVoltage(random.nextInt(100, 200));
    }

    @Override
    public String toString() {
        return "Wrong Voltage -> " + super.toString();
    }
}
