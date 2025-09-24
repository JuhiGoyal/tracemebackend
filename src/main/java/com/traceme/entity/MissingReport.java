package com.traceme.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "missing_reports", indexes = {
        @Index(name = "idx_missing_location", columnList = "location")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MissingReport {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "reporter_id")
    private User reporter;

    private String name;
    private Integer ageMin;
    private Integer ageMax;

    @Enumerated(EnumType.STRING)
    private Gender gender;

    private String photoUrl;

    /**
     * For simplicity store as "lat,lng" string.
     * If you want native POINT type, switch to geometry column and hibernate-spatial.
     */
    @Column(nullable = false)
    private String location;

    @Enumerated(EnumType.STRING)
    private Status status = Status.OPEN;

    @ManyToOne
    @JoinColumn(name = "verified_by")
    private User verifiedBy;

    private LocalDateTime createdAt = LocalDateTime.now();

    public enum Gender { MALE, FEMALE, OTHER }
    public enum Status { OPEN, IN_PROGRESS, FOUND, REUNITED, CLOSED }
}
