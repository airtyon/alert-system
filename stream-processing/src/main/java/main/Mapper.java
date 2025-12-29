package main;

import enums.Attribute;
import enums.Condition;
import model.ChargerLog;

import java.util.EnumMap;
import java.util.Objects;
import java.util.Optional;
import java.util.function.BiPredicate;
import java.util.function.ToIntFunction;

import static enums.Attribute.CURRENT;
import static enums.Attribute.TEMPERATURE;
import static enums.Attribute.VOLTAGE;
import static enums.Condition.EQUAL;
import static enums.Condition.GREATER;
import static enums.Condition.GREATER_OR_EQUAL;
import static enums.Condition.LESS;
import static enums.Condition.LESS_OR_EQUAL;
import static enums.Condition.NOT_EQUAL;

public class Mapper {
    private static EnumMap<Condition, BiPredicate<Integer, Integer>> CONDITIONS = populateConditions();
    private static EnumMap<Attribute, ToIntFunction<ChargerLog>> ATTRIBUTES = populateAttributes();

    static Optional<ToIntFunction<ChargerLog>> getActualValue(Attribute attribute) {
        return Optional.ofNullable(ATTRIBUTES.get(attribute));
    }

    static Optional<BiPredicate<Integer, Integer>> getCondition(Condition condition) {
        return Optional.ofNullable(CONDITIONS.get(condition));
    }

    private static EnumMap<Condition, BiPredicate<Integer, Integer>> populateConditions() {
        CONDITIONS = new EnumMap<>(Condition.class);
        CONDITIONS.put(LESS, (actual, threshold) -> actual < threshold);
        CONDITIONS.put(LESS_OR_EQUAL, (actual, threshold) -> actual <= threshold);
        CONDITIONS.put(EQUAL, Objects::equals);
        CONDITIONS.put(GREATER, (actual, threshold) -> actual > threshold);
        CONDITIONS.put(GREATER_OR_EQUAL, (actual, threshold) -> actual >= threshold);
        CONDITIONS.put(NOT_EQUAL, (actual, threshold) -> !Objects.equals(actual, threshold));
        return CONDITIONS;
    }

    private static EnumMap<Attribute, ToIntFunction<ChargerLog>> populateAttributes() {
        ATTRIBUTES = new EnumMap<>(Attribute.class);
        ATTRIBUTES.put(CURRENT, ChargerLog::getCurrent);
        ATTRIBUTES.put(TEMPERATURE, ChargerLog::getTemperature);
        ATTRIBUTES.put(VOLTAGE, ChargerLog::getVoltage);
        return ATTRIBUTES;
    }
}
