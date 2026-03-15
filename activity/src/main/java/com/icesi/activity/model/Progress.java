package com.icesi.activity.model;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "progress")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Progress {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "completed_sets")
    private Integer completedSets;

    @Column(name = "completed_reps")
    private Integer completedReps;

    @Column(name = "completed_time")
    private Integer completedTime;

    @Column(name = "weight_used", precision = 5, scale = 2)
    private BigDecimal weightUsed;

    @Column(name = "effort_level")
    private Integer effortLevel;

    @Column(name = "notes_text", length = 200)
    private String notesText;

    @Column(name = "is_completed", nullable = false)
    private Boolean isCompleted = false;

    @Column(name = "heart_rate")
    private Integer heartRate;

    @Column(name = "distance_value", precision = 5, scale = 2)
    private BigDecimal distanceValue;

    // Relaciones
    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne
    @JoinColumn(name = "exercise_id", nullable = false)
    private Exercise exercise;

    @ManyToOne
    @JoinColumn(name = "workout_session_id", nullable = false)
    private WorkoutSession workoutSession;
}