package com.traceme.repository;

import com.traceme.entity.SightingReport;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SightingReportRepository extends JpaRepository<SightingReport, Long> {
}
