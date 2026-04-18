package com.icesi.activity.controller;

import com.icesi.activity.model.Report;
import com.icesi.activity.security.CustomUserDetails;
import com.icesi.activity.service.IReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
public class ReportApiController {

    private final IReportService reportService;

    // GET /api/reports
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<Report>> getAll() {
        return ResponseEntity.ok(reportService.findAll());
    }

    // GET /api/reports/{id}
    @GetMapping("/{id}")
    public ResponseEntity<Report> getById(@PathVariable Long id) {
        return reportService.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // GET /api/reports/my
    @GetMapping("/my")
    public ResponseEntity<List<Report>> getMine(Authentication auth) {
        return ResponseEntity.ok(reportService.findByUser(extractUserId(auth)));
    }

    // GET /api/reports/my/since?from=yyyy-MM-dd
    @GetMapping("/my/since")
    public ResponseEntity<List<Report>> getMySince(
            Authentication auth,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from) {
        return ResponseEntity.ok(reportService.findByUserSince(extractUserId(auth), from));
    }

    // GET /api/reports/user/{userId}  — ADMIN or TRAINER
    @GetMapping("/user/{userId}")
    @PreAuthorize("hasAnyRole('ADMIN','TRAINER')")
    public ResponseEntity<List<Report>> getByUser(@PathVariable Long userId) {
        return ResponseEntity.ok(reportService.findByUser(userId));
    }

    // POST /api/reports/generate
    // Body: { "userId": 2, "reportType": "WEEKLY", "startDate": "2024-01-01",
    //         "endDate": "2024-01-07", "includeCharts": true }
    @PostMapping("/generate")
    public ResponseEntity<Report> generate(
            Authentication auth,
            @RequestBody Map<String, Object> body) {

        Long generatedById = extractUserId(auth);
        Long userId = body.containsKey("userId")
                ? Long.valueOf(body.get("userId").toString())
                : generatedById;

        String reportType  = body.getOrDefault("reportType", "PROGRESS").toString();
        LocalDate startDate = LocalDate.parse(body.get("startDate").toString());
        LocalDate endDate   = LocalDate.parse(body.get("endDate").toString());
        boolean includeCharts = Boolean.parseBoolean(
                body.getOrDefault("includeCharts", "true").toString());

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(reportService.generate(userId, generatedById,
                        reportType, startDate, endDate, includeCharts));
    }

    // DELETE /api/reports/{id}
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        reportService.delete(id);
        return ResponseEntity.noContent().build();
    }

    private Long extractUserId(Authentication auth) {
        if (auth.getPrincipal() instanceof CustomUserDetails ud) return ud.getId();
        throw new RuntimeException("Usuario no autenticado");
    }
}

