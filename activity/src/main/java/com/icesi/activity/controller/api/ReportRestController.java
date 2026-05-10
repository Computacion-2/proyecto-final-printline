package com.icesi.activity.controller.api;

import com.icesi.activity.dto.*;
import com.icesi.activity.mapper.ReportMapper;
import com.icesi.activity.security.CustomUserDetails;
import com.icesi.activity.service.IReportService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "Reportes", description = "Generación y consulta de reportes de progreso personal")
@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
public class ReportRestController {

    private final IReportService reportService;
    private final ReportMapper   reportMapper;

    @Operation(summary = "Listar todos los reportes", description = "Solo ADMIN.")
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<ReportResponseDto>> getAll() {
        return ResponseEntity.ok(reportMapper.toDtoList(reportService.findAll()));
    }

    @Operation(summary = "Obtener reporte por ID")
    @GetMapping("/{id}")
    public ResponseEntity<ReportResponseDto> getById(@PathVariable Long id) {
        return reportMapper.toDto(reportService.findById(id)
                .orElseThrow(() -> new RuntimeException("Reporte con id " + id + " no encontrado")))
                == null ? ResponseEntity.notFound().build()
                : ResponseEntity.ok(reportMapper.toDto(reportService.findById(id).get()));
    }

    @Operation(summary = "Mis reportes generados")
    @GetMapping("/my")
    public ResponseEntity<List<ReportResponseDto>> getMine(Authentication auth) {
        Long uid = ((CustomUserDetails) auth.getPrincipal()).getId();
        return ResponseEntity.ok(reportMapper.toDtoList(reportService.findByUser(uid)));
    }

    @Operation(summary = "Reportes de un usuario específico")
    @GetMapping("/user/{userId}")
    @PreAuthorize("hasAnyRole('ADMIN','TRAINER')")
    public ResponseEntity<List<ReportResponseDto>> getByUser(@PathVariable Long userId) {
        return ResponseEntity.ok(reportMapper.toDtoList(reportService.findByUser(userId)));
    }

    @Operation(summary = "Generar reporte", description = "Tipos: WEEKLY, MONTHLY, EXERCISE, PROGRESS.")
    @PostMapping("/generate")
    public ResponseEntity<ReportResponseDto> generate(@Valid @RequestBody ReportGenerateDto dto,
                                                      Authentication auth) {
        Long uid = ((CustomUserDetails) auth.getPrincipal()).getId();
        Long targetUserId = dto.getUserId() != null ? dto.getUserId() : uid;
        var report = reportService.generate(targetUserId, uid,
                dto.getReportType(), dto.getStartDate(), dto.getEndDate(), dto.getIncludeCharts());
        return ResponseEntity.status(HttpStatus.CREATED).body(reportMapper.toDto(report));
    }

    @Operation(summary = "Eliminar reporte", description = "Solo ADMIN.")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        reportService.delete(id);
        return ResponseEntity.noContent().build();
    }
}