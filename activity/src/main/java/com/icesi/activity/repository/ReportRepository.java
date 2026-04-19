package com.icesi.activity.repository;

import com.icesi.activity.model.Report;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface ReportRepository extends JpaRepository<Report, Long> {

    List<Report> findByUserIdOrderByGenerationDateDesc(Long userId);

    List<Report> findByCreatedById(Long generatedById);

    List<Report> findByReportType(String reportType);

    List<Report> findByUserIdAndStartDateGreaterThanEqual(Long userId, LocalDate from);
}