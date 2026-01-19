package store;

import java.time.Instant;
import java.util.Map;
import java.util.Optional;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.IntStream;

public class ChargerStore {
    private static final int CAPACITY = 1_000;
    private static final int LENGTH = 7;
    private static final String CANDIDATE_CHARS = "ABCDEFGHIJKLMNOPQRSTUVWXYZ1234567890";
    public static final long ALIVE = -1L;

    private static final Random random = new Random();
    private static final Map<String, ChargerState> CHARGERS = new ConcurrentHashMap<>();

    private static ChargerStore instance;

    private enum State {
        FAULTED,
        WRONG_CURRENT,
        WRONG_TEMPERATURE,
        WRONG_VOLTAGE,
        NO_HEARTBEAT,
        HEALTHY
    }

    private record ChargerState(State state, long timestamp) {
    }

    private ChargerStore() {
        IntStream.range(0, CAPACITY).forEach(__ -> CHARGERS.put(generateChargerId(), new ChargerState(State.HEALTHY, ALIVE)));
    }

    public static ChargerStore getInstance() {
        if (instance == null) {
            instance = new ChargerStore();
        }
        return instance;
    }

    private static String generateChargerId() {
        final var sb = new StringBuilder();
        for (int i = 0; i < LENGTH; i++) {
            sb.append(CANDIDATE_CHARS.charAt(random.nextInt(CANDIDATE_CHARS.length())));
        }

        return sb.toString();
    }

    public String faulted() {
        return update(State.FAULTED);
    }

    public String wrongCurrent() {
        return update(State.WRONG_CURRENT);
    }

    public String wrongTemperature() {
        return update(State.WRONG_TEMPERATURE);
    }

    public String wrongVoltage() {
        return update(State.WRONG_VOLTAGE);
    }

    public String noHeartbeat() {
        Optional<Map.Entry<String, ChargerState>> firstHealthy = getFirstHealthy();

        firstHealthy
                .ifPresent(entry -> entry.setValue(new ChargerState(State.NO_HEARTBEAT, Instant.now().toEpochMilli())));

        return firstHealthy.orElseThrow(RuntimeException::new).getKey();
    }

    public String healthy() {
        Optional<Map.Entry<String, ChargerState>> firstHealthy = getFirstHealthy();
        return firstHealthy.orElseThrow(RuntimeException::new).getKey();
    }

    public String cleanUpChargerStates() {
        Optional<Map.Entry<String, ChargerState>> first = CHARGERS.entrySet()
                .stream()
                .filter(entry -> entry.getValue().state != State.HEALTHY)
                .findFirst();

        first
                .ifPresent(entry -> entry.setValue(new ChargerState(State.HEALTHY, ALIVE)));

        return first.orElseThrow(RuntimeException::new).getKey();
    }

    private Optional<Map.Entry<String, ChargerState>> getFirstHealthy() {
        return CHARGERS.entrySet()
                .stream()
                .filter(entry -> entry.getValue().state == State.HEALTHY)
                .findFirst();
    }

    private String update(State state) {
        Optional<Map.Entry<String, ChargerState>> firstHealthy = getFirstHealthy();

        getFirstHealthy()
                .ifPresent(entry -> entry.setValue(new ChargerState(state, ALIVE)));

        return firstHealthy.orElseThrow(RuntimeException::new).getKey();
    }
}
