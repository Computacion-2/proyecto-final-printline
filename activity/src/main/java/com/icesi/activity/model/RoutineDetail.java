package com.icesi.activity.model;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "routine_details")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RoutineDetail {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "order_number", nullable = false)
    private Integer orderNumber;

    @Column(name = "repetitions")
    private Integer repetitions;

    @Column(name = "sets_number")
    private Integer setsNumber;

    @Column(name = "week_day", nullable = false, length = 20)
    private String weekDay;

    @Column(name = "rest_seconds")
    private Integer restSeconds;

    @Column(name = "weight_value", precision = 5, scale = 2)
    private BigDecimal weightValue;

    @Column(name = "notes_text", length = 200)
    private String notesText;

    // Relaciones
    @ManyToOne
    @JoinColumn(name = "routine_id", nullable = false)
    private Routine routine;

    @ManyToOne
    @JoinColumn(name = "exercise_id", nullable = false)
    private Exercise exercise;
}