package model;

public final class WrongCurrentLog extends ChargerLog{
    public WrongCurrentLog(String chargerId) {
        super(chargerId);
        logStatus = "WRONG CURRENT";
    }

    @Override
    public void setCurrent(int current) {
        super.setCurrent(random.nextInt(200, 300));
    }
}
