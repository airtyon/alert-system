package de.ertjon.alertmanager.controller;

import de.ertjon.alertmanager.service.WarningStreamService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import static org.springframework.http.MediaType.TEXT_EVENT_STREAM_VALUE;

@RestController
public class WarningStreamController {
    private final WarningStreamService warningStreamService;

    public WarningStreamController(WarningStreamService warningStreamService) {
        this.warningStreamService = warningStreamService;
    }

    @GetMapping(path = "/warnings/stream", produces = TEXT_EVENT_STREAM_VALUE)
    public SseEmitter streamWarnings() {
        return warningStreamService.subscribe();
    }
}
