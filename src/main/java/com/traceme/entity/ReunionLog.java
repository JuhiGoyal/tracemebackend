package com.traceme.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "reunion_logs")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReunionLog {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "missing_report_id")
    private MissingReport missingReport;

    @ManyToOne
    @JoinColumn(name = "sighting_report_id")
    private SightingReport sightingReport;

    @ManyToOne
    @JoinColumn(name = "confirmed_by")
    private User confirmedBy;

    @Column(columnDefinition = "TEXT")
    private String notes;

    private LocalDateTime resolvedAt;
}
