package model;

public final class WrongVoltageLog extends ChargerLog{
    public WrongVoltageLog(String chargerId) {
        super(chargerId);
        logStatus = "WRONG VOLTAGE";
    }

    @Override
    public void setVoltage(int voltage) {
        super.setVoltage(random.nextInt(100, 200));
    }
}
