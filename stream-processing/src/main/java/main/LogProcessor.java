package main;

import enums.Attribute;
import enums.Condition;
import model.AlertCreatedEvent;
import model.ChargerLog;
import model.Warning;
import org.apache.flink.api.common.state.BroadcastState;
import org.apache.flink.api.common.state.MapStateDescriptor;
import org.apache.flink.api.common.state.ReadOnlyBroadcastState;
import org.apache.flink.streaming.api.functions.co.BroadcastProcessFunction;
import org.apache.flink.util.Collector;

import java.util.Map;
import java.util.Optional;
import java.util.function.BiPredicate;
import java.util.function.ToIntFunction;

import static main.Mapper.getActualValue;
import static main.Mapper.getCondition;

public class LogProcessor extends BroadcastProcessFunction<ChargerLog, AlertCreatedEvent, Warning> {
    private final MapStateDescriptor<String, AlertCreatedEvent> stateDescriptor;

    public LogProcessor(MapStateDescriptor<String, AlertCreatedEvent> stateDescriptor) {
        this.stateDescriptor = stateDescriptor;
    }

    @Override
    public void processElement(ChargerLog chargerLog, BroadcastProcessFunction<ChargerLog, AlertCreatedEvent, Warning>.ReadOnlyContext readOnlyContext, Collector<Warning> collector) throws Exception {
        ReadOnlyBroadcastState<String, AlertCreatedEvent> broadcastState = readOnlyContext.getBroadcastState(stateDescriptor);

        for (Map.Entry<String, AlertCreatedEvent> entry : broadcastState.immutableEntries()) {
            AlertCreatedEvent event = entry.getValue();

            if (event.isActive()) {
                Attribute attribute = event.getExpression().getAttribute();
                Condition condition = event.getExpression().getCondition();
                String value = event.getExpression().getValue().toString();
                int threshold = Integer.parseInt(value);

                Optional<ToIntFunction<ChargerLog>> optionalAttribute = getActualValue(attribute);
                Optional<BiPredicate<Integer, Integer>> optionalCondition = getCondition(condition);

                if (optionalAttribute.isEmpty()) {
                    continue;
                }

                if (optionalCondition.isEmpty()) {
                    continue;
                }

                int actualValue = optionalAttribute.get().applyAsInt(chargerLog);
                if (optionalCondition.get().test(actualValue, threshold)) {
                    collector.collect(
                            new Warning(
                                    event.getUser(),
                                    chargerLog.getChargerId(),
                                    chargerLog.getTimestamp(),
                                    chargerLog.getTemperature(),
                                    chargerLog.getVoltage(),
                                    chargerLog.getCurrent(),
                                    chargerLog.getErrorCode(),
                                    chargerLog.getStatus()
                            )
                    );
                }
            }
        }
    }

    @Override
    public void processBroadcastElement(AlertCreatedEvent alertCreatedEvent, BroadcastProcessFunction<ChargerLog, AlertCreatedEvent, Warning>.Context context, Collector<Warning> collector) throws Exception {
        BroadcastState<String, AlertCreatedEvent> broadcastState = context.getBroadcastState(stateDescriptor);

        if (alertCreatedEvent.isActive()) {
            broadcastState.put(alertCreatedEvent.getId(), alertCreatedEvent);
        } else {
            broadcastState.remove(alertCreatedEvent.getId());
        }
    }
}
