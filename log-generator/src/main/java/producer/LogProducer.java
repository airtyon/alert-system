package producer;

import model.ChargerLog;
import model.FaultedLog;
import model.UnavailableLog;
import model.WrongCurrentLog;
import model.WrongTemperatureLog;
import model.WrongVoltageLog;
import store.ChargerStore;

import java.util.Random;

public final class LogProducer {
    private static final Random random = new Random();
    private static final ChargerStore chargerStore =  ChargerStore.getInstance();

    private LogProducer() {
    }

    public static ChargerLog produce() {
        int number = random.nextInt(0, 12);

        return switch (number) {
            case 0 -> new FaultedLog(chargerStore.faulted());
            case 1 -> new WrongCurrentLog(chargerStore.wrongCurrent());
            case 2 -> new WrongTemperatureLog(chargerStore.wrongTemperature());
            case 3 -> new WrongVoltageLog(chargerStore.wrongVoltage());
            case 4 -> new UnavailableLog(chargerStore.noHeartbeat());
            default -> new ChargerLog(chargerStore.healthy());
        };
    }
}
