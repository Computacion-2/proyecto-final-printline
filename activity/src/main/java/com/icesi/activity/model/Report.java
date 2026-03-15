package com.icesi.activity.model;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "reports")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Report {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "generation_date", nullable = false)
    private LocalDateTime generationDate;

    @Column(name = "report_type", nullable = false, length = 50)
    private String reportType;

    @Column(name = "report_format", nullable = false, length = 20)
    private String reportFormat;

    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @Column(name = "end_date", nullable = false)
    private LocalDate endDate;

    @Column(name = "report_title", nullable = false, length = 80)
    private String reportTitle;

    @Column(name = "file_url", length = 200)
    private String fileUrl;

    @Column(name = "include_charts")
    private Boolean includeCharts;

    // Relaciones
    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne
    @JoinColumn(name = "generated_by_user_id", nullable = false)
    private User createdBy;
}