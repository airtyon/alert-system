package de.ertjon.alertmanager.controller;

import de.ertjon.alertmanager.service.StatsStreamService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import static org.springframework.http.MediaType.TEXT_EVENT_STREAM_VALUE;

@RestController
public class StatsStreamController {
    private final StatsStreamService statsStreamService;

    public StatsStreamController(StatsStreamService statsStreamService) {
        this.statsStreamService = statsStreamService;
    }

    @GetMapping(path = "/stats/stream", produces = TEXT_EVENT_STREAM_VALUE)
    public SseEmitter streamStats() {
        return statsStreamService.subscribe();
    }
}
