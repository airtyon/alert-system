package producer;

import model.ChargerLog;
import model.FaultedLog;
import model.WrongCurrentLog;
import model.WrongTemperatureLog;
import model.WrongVoltageLog;

import java.util.Random;

public class LogProducer {
    private static final Random random = new Random();

    public static ChargerLog produce() {
        int number = random.nextInt(0, 12);
        final String chargerId = generateChargerId();

        return switch (number) {
            case 0 -> new FaultedLog(chargerId);
            case 1 -> new WrongCurrentLog(chargerId);
            case 2 -> new WrongTemperatureLog(chargerId);
            case 3 -> new WrongVoltageLog(chargerId);
            default -> new ChargerLog(chargerId);
        };
    }

    private static String generateChargerId() {
        return generateRandomChars("ABCDEFGHIJKLMNOPQRSTUVWXYZ1234567890", 7);
    }

    public static String generateRandomChars(String candidateChars, int length) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < length; i++) {
            sb.append(
                    candidateChars.charAt(random.nextInt(candidateChars
                            .length())));
        }

        return sb.toString();
    }

}
