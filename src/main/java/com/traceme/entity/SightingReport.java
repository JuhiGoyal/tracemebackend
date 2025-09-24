package com.traceme.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "sighting_reports")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SightingReport {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "reporter_id")
    private User reporter;

    /**
     * traitsJson example: {"age":30,"gender":"MALE","clothes":"blue t-shirt"}
     */
    @Column(columnDefinition = "TEXT")
    private String traitsJson;

    private String photoUrl;
    private String location; // "lat,lng"
    private Long matchedReportId;

    private LocalDateTime createdAt = LocalDateTime.now();
}
