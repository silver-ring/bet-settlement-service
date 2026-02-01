package com.sportygroup.settlement.controller;

import com.sportygroup.settlement.dto.EventOutcomeRequest;
import com.sportygroup.settlement.kafka.EventOutcomeProducer;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/events")
public class EventOutcomeController {

    private final EventOutcomeProducer eventOutcomeProducer;

    public EventOutcomeController(EventOutcomeProducer eventOutcomeProducer) {
        this.eventOutcomeProducer = eventOutcomeProducer;
    }

    @PostMapping("/outcomes")
    public ResponseEntity<Map<String, String>> publishOutcome(@Valid @RequestBody EventOutcomeRequest request) {
        eventOutcomeProducer.send(request);
        return ResponseEntity.accepted()
                .body(Map.of("status", "accepted", "eventId", request.eventId()));
    }
}
