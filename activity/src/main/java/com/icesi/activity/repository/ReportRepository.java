package com.icesi.activity.repository;

import com.icesi.activity.model.Report;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ReportRepository extends JpaRepository<Report, Long> {

    List<Report> findByUserIdOrderByGenerationDateDesc(Long userId);

    List<Report> findByGeneratedById(Long generatedById);

    List<Report> findByReportType(String reportType);
}