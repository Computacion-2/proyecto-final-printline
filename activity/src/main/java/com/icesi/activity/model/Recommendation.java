package com.icesi.activity.model;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "recommendations")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Recommendation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "recommendation_title", nullable = false, length = 100)
    private String recommendationTitle;

    @Column(name = "recommendation_date", nullable = false)
    private LocalDateTime recommendationDate;

    @Column(name = "recommendation_type", nullable = false, length = 80)
    private String recommendationType;

    @Column(name = "recommendation_content", nullable = false, length = 500)
    private String recommendationContent;

    @Column(name = "read_flag", nullable = false)
    private Boolean readFlag = false;

    @Column(name = "read_date")
    private LocalDateTime readDate;

    @Column(name = "valid_until_date")
    private LocalDate validUntilDate;

    // Relaciones
    @ManyToOne
    @JoinColumn(name = "trainer_user_id", nullable = false)
    private User trainer;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
}