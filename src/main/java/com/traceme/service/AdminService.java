package com.traceme.service;

import com.traceme.entity.MissingReport;
import com.traceme.entity.User;
import com.traceme.repository.MissingReportRepository;
import com.traceme.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AdminService {

    private final UserRepository userRepo;
    private final MissingReportRepository missingRepo;

    public AdminService(UserRepository userRepo, MissingReportRepository missingRepo) {
        this.userRepo = userRepo;
        this.missingRepo = missingRepo;
    }

    @Transactional
    public void assignCase(Long reportId, Long policeUserId) {
        MissingReport mr = missingRepo.findById(reportId).orElseThrow(() -> new RuntimeException("Report not found"));
        User police = userRepo.findById(policeUserId).orElseThrow(() -> new RuntimeException("User not found"));
        // For now we set verified_by to represent assignment; in production create assignment table
        mr.setVerifiedBy(police);
        missingRepo.save(mr);
    }

    // additional admin actions: CRUD on users, reports...
}
