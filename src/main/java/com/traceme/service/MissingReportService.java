package com.traceme.service;

import com.traceme.entity.MissingReport;
import com.traceme.entity.User;
import com.traceme.repository.MissingReportRepository;
import com.traceme.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class MissingReportService {
    private final MissingReportRepository missingRepo;
    private final UserRepository userRepo;

    public MissingReportService(MissingReportRepository missingRepo, UserRepository userRepo) {
        this.missingRepo = missingRepo;
        this.userRepo = userRepo;
    }

    @Transactional
    public MissingReport create(MissingReport payload, String username) {
        User reporter = userRepo.findByUsername(username).orElseThrow(() -> new RuntimeException("Reporter not found"));
        payload.setReporter(reporter);
        payload.setStatus(MissingReport.Status.OPEN);
        return missingRepo.save(payload);
    }

    public List<MissingReport> search(MissingReport.Gender gender, Integer age) {
        return missingRepo.search(gender, age);
    }

    @Transactional
    public MissingReport updateStatus(Long id, MissingReport.Status status) {
        MissingReport mr = missingRepo.findById(id).orElseThrow(() -> new RuntimeException("Not found"));
        mr.setStatus(status);
        return missingRepo.save(mr);
    }

    @Transactional
    public MissingReport verify(Long id, String verifierUsername, boolean approve) {
        MissingReport mr = missingRepo.findById(id).orElseThrow(() -> new RuntimeException("Not found"));
        User verifier = userRepo.findByUsername(verifierUsername).orElseThrow(() -> new RuntimeException("Verifier not found"));
        if (approve) {
            mr.setVerifiedBy(verifier);
        } else {
            mr.setStatus(MissingReport.Status.CLOSED);
        }
        return missingRepo.save(mr);
    }
}
