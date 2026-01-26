package store;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.IntStream;

import static java.time.Instant.now;

public final class ChargerStore {
    private static final int CAPACITY = 100;
    private static final int LENGTH = 7;
    private static final String CANDIDATE_CHARS = "ABCDEFGHIJKLMNOPQRSTUVWXYZ1234567890";
    public static final long ALIVE = -1L;
    private static final int TWO_MINUTES = 120_000;

    private static final Random random = new Random();
    private static final Map<String, ChargerState> CHARGERS = new ConcurrentHashMap<>();
    private static final List<String> CHARGER_IDS = new ArrayList<>();
    private final AtomicInteger roundRobinIndex = new AtomicInteger(0);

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
        IntStream.range(0, CAPACITY).forEach(__ -> {
            String id = generateChargerId();
            CHARGERS.put(id, new ChargerState(State.HEALTHY, ALIVE));
            CHARGER_IDS.add(id);
        });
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
        return update(State.NO_HEARTBEAT);
    }

    public String healthy() {
        return update(State.HEALTHY);
    }

    private String nextChargerRoundRobin() {
        int index = roundRobinIndex.getAndUpdate(i -> (i + 1) % CHARGER_IDS.size());
        return CHARGER_IDS.get(index);
    }

    private String update(State state) {
        String chargerId = nextChargerRoundRobin();
        ChargerState oldChargerState = CHARGERS.get(chargerId);

        long now = now().toEpochMilli();

        if (oldChargerState.state == State.NO_HEARTBEAT) {
            if (now - oldChargerState.timestamp > TWO_MINUTES) {
                CHARGERS.put(chargerId, new ChargerState(state, ALIVE));
                return chargerId;
            }
            return update(state);
        }

        long timestamp = state == State.NO_HEARTBEAT ? now : ALIVE;
        CHARGERS.put(chargerId, new ChargerState(state, timestamp));

        return chargerId;
    }
}
