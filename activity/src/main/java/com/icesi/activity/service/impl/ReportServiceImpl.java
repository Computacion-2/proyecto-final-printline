package com.icesi.activity.service.impl;

import com.icesi.activity.model.Report;
import com.icesi.activity.model.User;
import com.icesi.activity.repository.ReportRepository;
import com.icesi.activity.repository.UserRepository;
import com.icesi.activity.service.IReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ReportServiceImpl implements IReportService {

    private final ReportRepository reportRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional
    public Report generate(Long userId, Long generatedByUserId,
                           String reportType, LocalDate startDate, LocalDate endDate,
                           boolean includeCharts) {
        if (startDate.isAfter(endDate)) {
            throw new RuntimeException("La fecha de inicio no puede ser posterior a la fecha de fin");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
        User generator = userRepository.findById(generatedByUserId)
                .orElseThrow(() -> new RuntimeException("Usuario generador no encontrado"));

        String title = buildTitle(reportType, startDate, endDate);

        Report report = new Report();
        report.setUser(user);
        report.setCreatedBy(generator);
        report.setReportType(reportType != null ? reportType : "PROGRESS");
        report.setReportFormat("PDF");
        report.setStartDate(startDate);
        report.setEndDate(endDate);
        report.setReportTitle(title);
        report.setGenerationDate(LocalDateTime.now());
        report.setIncludeCharts(includeCharts);
        // fileUrl would be set by an async PDF generation job in production
        report.setFileUrl("/reports/" + userId + "/" + reportType + "_" +
                startDate + "_" + endDate + ".pdf");

        return reportRepository.save(report);
    }

    @Override
    public Optional<Report> findById(Long id) {
        return reportRepository.findById(id);
    }

    @Override
    public List<Report> findAll() {
        return reportRepository.findAll();
    }

    @Override
    @Transactional
    public void delete(Long id) {
        if (!reportRepository.existsById(id)) {
            throw new RuntimeException("Reporte no encontrado");
        }
        reportRepository.deleteById(id);
    }

    @Override
    public List<Report> findByUser(Long userId) {
        return reportRepository.findByUserIdOrderByGenerationDateDesc(userId);
    }

    @Override
    public List<Report> findByType(String type) {
        return reportRepository.findByReportType(type);
    }

    @Override
    public List<Report> findByUserSince(Long userId, LocalDate from) {
        return reportRepository.findByUserIdAndStartDateGreaterThanEqual(userId, from);
    }

    // Helper
    private String buildTitle(String type, LocalDate start, LocalDate end) {
        return switch (type != null ? type.toUpperCase() : "PROGRESS") {
            case "WEEKLY"   -> "Reporte Semanal de Progreso (" + start + " – " + end + ")";
            case "MONTHLY"  -> "Reporte Mensual de Progreso (" + start.getMonth() + " " + start.getYear() + ")";
            case "EXERCISE" -> "Reporte por Ejercicio (" + start + " – " + end + ")";
            default          -> "Reporte de Progreso (" + start + " – " + end + ")";
        };
    }
}

