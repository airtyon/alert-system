package main;

import model.ChargerLog;
import model.HeartbeatWarning;
import org.apache.flink.api.common.functions.OpenContext;
import org.apache.flink.api.common.state.ValueState;
import org.apache.flink.api.common.state.ValueStateDescriptor;
import org.apache.flink.streaming.api.functions.KeyedProcessFunction;
import org.apache.flink.util.Collector;

import static enums.ChargerStatus.UNAVAILABLE;

public class HeartbeatProcessor extends KeyedProcessFunction<String, ChargerLog, HeartbeatWarning> {

    private static final int TWO_MINUTES = 120_000;
    private ValueState<Long> inactivityTimerState;

    @Override
    public void open(OpenContext openContext) {
        inactivityTimerState = getRuntimeContext().getState(new ValueStateDescriptor<>("inactivityTimerState", Long.class));
    }

    @Override
    public void processElement(ChargerLog chargerLog, KeyedProcessFunction<String, ChargerLog, HeartbeatWarning>.Context context, Collector<HeartbeatWarning> collector) throws Exception {
        Long prevTimerTimestamp = inactivityTimerState.value();
        if (prevTimerTimestamp != null) {
            context.timerService().deleteProcessingTimeTimer(prevTimerTimestamp);
        }
        long newTimerTimestamp = context.timerService().currentProcessingTime() + TWO_MINUTES;
        context.timerService().registerProcessingTimeTimer(newTimerTimestamp);
        inactivityTimerState.update(newTimerTimestamp);
    }

    @Override
    public void onTimer(long timestamp, KeyedProcessFunction<String, ChargerLog, HeartbeatWarning>.OnTimerContext ctx, Collector<HeartbeatWarning> out) {
        out.collect(
                new  HeartbeatWarning(
                        ctx.getCurrentKey(),
                        "No Heartbeat for at least 2 minutes",
                        timestamp,
                        UNAVAILABLE
                )
        );

        inactivityTimerState.clear();
    }
}
