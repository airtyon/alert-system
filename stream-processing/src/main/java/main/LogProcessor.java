package main;

import enums.Attribute;
import enums.Condition;
import model.AlertCreatedEvent;
import model.ChargerLog;
import org.apache.flink.api.common.state.BroadcastState;
import org.apache.flink.api.common.state.MapStateDescriptor;
import org.apache.flink.api.common.state.ReadOnlyBroadcastState;
import org.apache.flink.streaming.api.functions.co.BroadcastProcessFunction;
import org.apache.flink.util.Collector;

import java.util.Map;

import static enums.Attribute.CURRENT;
import static enums.Attribute.TEMPERATURE;
import static enums.Attribute.VOLTAGE;
import static enums.Condition.EQUAL;
import static enums.Condition.GREATER;
import static enums.Condition.GREATER_OR_EQUAL;
import static enums.Condition.LESS;
import static enums.Condition.LESS_OR_EQUAL;

public class LogProcessor extends BroadcastProcessFunction<ChargerLog, AlertCreatedEvent, ChargerLog> {
    private final MapStateDescriptor<String, AlertCreatedEvent> stateDescriptor;

    public LogProcessor(MapStateDescriptor<String, AlertCreatedEvent> stateDescriptor) {
        this.stateDescriptor = stateDescriptor;
    }

    @Override
    public void processElement(ChargerLog chargerLog, BroadcastProcessFunction<ChargerLog, AlertCreatedEvent, ChargerLog>.ReadOnlyContext readOnlyContext, Collector<ChargerLog> collector) throws Exception {
        ReadOnlyBroadcastState<String, AlertCreatedEvent> broadcastState = readOnlyContext.getBroadcastState(stateDescriptor);

        for (Map.Entry<String, AlertCreatedEvent> entry : broadcastState.immutableEntries()) {
            AlertCreatedEvent event = entry.getValue();

            if (event.isActive()) {
                Attribute attribute = event.getExpression().getAttribute();
                Condition condition = event.getExpression().getCondition();
                String value = event.getExpression().getValue().toString();

                if (attribute == CURRENT) {
                    if (condition == LESS_OR_EQUAL) {
                        if (Integer.parseInt(value) >= chargerLog.getCurrent()) {
                            collector.collect(chargerLog);
                        }
                    } else if (condition == EQUAL) {
                        if (Integer.parseInt(value) == chargerLog.getCurrent()) {
                            collector.collect(chargerLog);
                        }
                    } else if (condition == LESS) {
                        if (Integer.parseInt(value) > chargerLog.getCurrent()) {
                            collector.collect(chargerLog);
                        }
                    } else if (condition == GREATER) {
                        if (Integer.parseInt(value) < chargerLog.getCurrent()) {
                            collector.collect(chargerLog);
                        }
                    } else if (condition == GREATER_OR_EQUAL) {
                        if (Integer.parseInt(value) <= chargerLog.getCurrent()) {
                            collector.collect(chargerLog);
                        }
                    } else {
                        if (Integer.parseInt(value) != chargerLog.getCurrent()) {
                            collector.collect(chargerLog);
                        }
                    }
                } else if (attribute == TEMPERATURE) {
                    if (condition == LESS_OR_EQUAL) {
                        if (Integer.parseInt(value) >= chargerLog.getTemperature()) {
                            collector.collect(chargerLog);
                        }
                    } else if (condition == EQUAL) {
                        if (Integer.parseInt(value) == chargerLog.getTemperature()) {
                            collector.collect(chargerLog);
                        }
                    } else if (condition == LESS) {
                        if (Integer.parseInt(value) > chargerLog.getTemperature()) {
                            collector.collect(chargerLog);
                        }
                    } else if (condition == GREATER) {
                        if (Integer.parseInt(value) < chargerLog.getTemperature()) {
                            collector.collect(chargerLog);
                        }
                    } else if (condition == GREATER_OR_EQUAL) {
                        if (Integer.parseInt(value) <= chargerLog.getTemperature()) {
                            collector.collect(chargerLog);
                        }
                    } else {
                        if (Integer.parseInt(value) != chargerLog.getTemperature()) {
                            collector.collect(chargerLog);
                        }
                    }
                } else if (attribute == VOLTAGE) {
                    if (condition == LESS_OR_EQUAL) {
                        if (Integer.parseInt(value) >= chargerLog.getVoltage()) {
                            collector.collect(chargerLog);
                        }
                    } else if (condition == EQUAL) {
                        if (Integer.parseInt(value) == chargerLog.getVoltage()) {
                            collector.collect(chargerLog);
                        }
                    } else if (condition == LESS) {
                        if (Integer.parseInt(value) > chargerLog.getVoltage()) {
                            collector.collect(chargerLog);
                        }
                    } else if (condition == GREATER) {
                        if (Integer.parseInt(value) < chargerLog.getVoltage()) {
                            collector.collect(chargerLog);
                        }
                    } else if (condition == GREATER_OR_EQUAL) {
                        if (Integer.parseInt(value) <= chargerLog.getVoltage()) {
                            collector.collect(chargerLog);
                        }
                    } else {
                        if (Integer.parseInt(value) != chargerLog.getVoltage()) {
                            collector.collect(chargerLog);
                        }
                    }
                }
            }
        }
    }

    @Override
    public void processBroadcastElement(AlertCreatedEvent alertCreatedEvent, BroadcastProcessFunction<ChargerLog, AlertCreatedEvent, ChargerLog>.Context context, Collector<ChargerLog> collector) throws Exception {
        BroadcastState<String, AlertCreatedEvent> broadcastState = context.getBroadcastState(stateDescriptor);

        if (alertCreatedEvent.isActive()) {
            broadcastState.put(alertCreatedEvent.getId(), alertCreatedEvent);
        }  else {
            broadcastState.remove(alertCreatedEvent.getId());
        }
    }
}
