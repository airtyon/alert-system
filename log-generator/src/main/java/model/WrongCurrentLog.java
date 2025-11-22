package model;

public final class WrongCurrentLog extends ChargerLog{
    public WrongCurrentLog(String chargerId) {
        super(chargerId);
        logStatus = "WRONG CURRENT";
        setCurrent(random.nextInt(200, 300));
    }
}
