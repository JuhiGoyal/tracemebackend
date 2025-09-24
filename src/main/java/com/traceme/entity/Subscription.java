package com.traceme.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "subscriptions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Subscription {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

    /**
     * filters JSON example: {"gender":"MALE","ageMin":20,"ageMax":50}
     */
    @Column(columnDefinition = "TEXT")
    private String filtersJson;

    private Double radiusKm;
    private Boolean active = true;
    private LocalDateTime createdAt = LocalDateTime.now();
}
