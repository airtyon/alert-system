package producer;

import model.ChargerLog;
import model.FaultedLog;
import model.UnavailableLog;
import model.WrongCurrentLog;
import model.WrongTemperatureLog;
import model.WrongVoltageLog;
import store.ChargerStore;

import java.util.List;
import java.util.Random;
import java.util.function.Supplier;

public final class LogProducer {
    private static final Random random = new Random();
    private static final ChargerStore chargerStore =  ChargerStore.getInstance();

    private static final List<RangeMapping> RANGES = List.of(
            new RangeMapping(0, 1, () -> new UnavailableLog(chargerStore.noHeartbeat())),
            new RangeMapping(1, 11, () -> new FaultedLog(chargerStore.faulted())),
            new RangeMapping(11, 21, () -> new WrongCurrentLog(chargerStore.wrongCurrent())),
            new RangeMapping(21, 31, () -> new WrongTemperatureLog(chargerStore.wrongTemperature())),
            new RangeMapping(31, 41, () -> new WrongVoltageLog(chargerStore.wrongVoltage()))
    );

    private record RangeMapping(int start, int end, Supplier<ChargerLog> logSupplier) {}

    private LogProducer() {
    }

    public static ChargerLog produce() {
        int number = random.nextInt(0, 100);

        for (RangeMapping range : RANGES) {
            if (range.start <= number &&  number <= range.end) {
                return range.logSupplier.get();
            }
        }

        return new ChargerLog(chargerStore.healthy());
    }
}
