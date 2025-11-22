package model;

public final class WrongCurrentLog extends ChargerLog{
    public WrongCurrentLog(String chargerId) {
        super(chargerId);
    }

    @Override
    public void setCurrent(int current) {
        super.setCurrent(random.nextInt(200, 300));
    }

    @Override
    public String toString() {
        return "Wrong Current -> " + super.toString();
    }
}
