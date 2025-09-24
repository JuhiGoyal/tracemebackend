package com.traceme.service;

import com.traceme.entity.Alert;
import com.traceme.entity.MissingReport;
import com.traceme.entity.User;
import com.traceme.repository.AlertRepository;
import com.traceme.repository.MissingReportRepository;
import com.traceme.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AlertService {
    private final AlertRepository alertRepo;
    private final UserRepository userRepo;
    private final MissingReportRepository missingRepo;

    public AlertService(AlertRepository alertRepo, UserRepository userRepo, MissingReportRepository missingRepo) {
        this.alertRepo = alertRepo;
        this.userRepo = userRepo;
        this.missingRepo = missingRepo;
    }

    @Transactional
    public Alert createAlert(Long userId, Long reportId, Alert.Type type, String message) {
        User u = userRepo.findById(userId).orElseThrow(() -> new RuntimeException("User not found"));
        MissingReport mr = missingRepo.findById(reportId).orElseThrow(() -> new RuntimeException("Report not found"));
        Alert a = Alert.builder().user(u).report(mr).type(type).message(message).build();
        return alertRepo.save(a);
    }

    public List<Alert> getAlertsForUser(Long userId) {
        return alertRepo.findByUserIdOrderByCreatedAtDesc(userId);
    }

    @Transactional
    public void markAsRead(Long alertId) {
        Alert a = alertRepo.findById(alertId).orElseThrow(() -> new RuntimeException("Alert not found"));
        a.setRead(true);
        alertRepo.save(a);
    }
}
