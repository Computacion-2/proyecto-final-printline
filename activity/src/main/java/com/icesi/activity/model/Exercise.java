package com.icesi.activity.model;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "exercises")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Exercise {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "exercise_name", nullable = false, length = 100)
    private String exerciseName;

    @Column(name = "exercise_type", nullable = false, length = 80)
    private String exerciseType;

    @Column(name = "exercise_desc", nullable = false, length = 500)
    private String exerciseDesc;

    @Column(name = "estimated_duration")
    private Integer estimatedDuration;

    @Column(name = "difficulty_level", nullable = false, length = 80)
    private String difficultyLevel;

    @Column(name = "video_url", length = 200)
    private String videoUrl;

    @Column(name = "image_url", length = 200)
    private String imageUrl;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;

    @Column(name = "is_predefined", nullable = false)
    private Boolean isPredefined = false;

    // Relaciones
    @ManyToOne
    @JoinColumn(name = "created_by_user_id", nullable = false)
    private User createdBy;

    @OneToMany(mappedBy = "exercise")
    private List<RoutineDetail> routineDetails = new ArrayList<>();

    @OneToMany(mappedBy = "exercise")
    private List<Progress> progresses = new ArrayList<>();
}