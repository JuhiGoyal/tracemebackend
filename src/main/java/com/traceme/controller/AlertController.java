package com.traceme.controller;

import com.traceme.entity.Alert;
import com.traceme.service.AlertService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/alerts")
public class AlertController {
    private final AlertService alertService;

    public AlertController(AlertService alertService) {
        this.alertService = alertService;
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<Alert>> getForUser(@PathVariable Long userId) {
        return ResponseEntity.ok(alertService.getAlertsForUser(userId));
    }

    @PostMapping("/mark-read/{id}")
    public ResponseEntity<?> markRead(@PathVariable Long id) {
        alertService.markAsRead(id);
        return ResponseEntity.ok("Marked read");
    }
}
