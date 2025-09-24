package com.traceme.repository;

import com.traceme.entity.MissingReport;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface MissingReportRepository extends JpaRepository<MissingReport, Long> {

    @Query("SELECT m FROM MissingReport m WHERE (:gender IS NULL OR m.gender = :gender) " +
            "AND (:age IS NULL OR (m.ageMin <= :age AND m.ageMax >= :age))")
    List<MissingReport> search(@Param("gender") MissingReport.Gender gender, @Param("age") Integer age);
}
