package com.icesi.activity.service;

import com.icesi.activity.model.Report;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface IReportService {

    Report generate(Long userId, Long generatedByUserId,
                    String reportType, LocalDate startDate, LocalDate endDate,
                    boolean includeCharts);
    Optional<Report> findById(Long id);
    List<Report> findAll();
    void delete(Long id);

    List<Report> findByUser(Long userId);
    List<Report> findByType(String type);
    List<Report> findByUserSince(Long userId, LocalDate from);
}