package com.icesi.activity.service;

import com.icesi.activity.model.Report;
import com.icesi.activity.model.User;
import com.icesi.activity.repository.ReportRepository;
import com.icesi.activity.repository.UserRepository;
import com.icesi.activity.service.impl.ReportServiceImpl;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("ReportServiceImpl – Tests unitarios")
class ReportServiceTest {

    @Mock private ReportRepository reportRepository;
    @Mock private UserRepository   userRepository;

    @InjectMocks
    private ReportServiceImpl reportService;

    // ── Fixtures ──────────────────────────────────────────────────────────────
    private User   student;
    private User   admin;
    private Report weeklyReport;
    private Report monthlyReport;

    @BeforeEach
    void setUp() {
        student = new User(); student.setId(1L); student.setName("Estudiante"); student.setActive(true);
        admin   = new User(); admin.setId(2L);   admin.setName("Admin");       admin.setActive(true);

        weeklyReport = new Report(); weeklyReport.setId(1L);
        weeklyReport.setUser(student); weeklyReport.setCreatedBy(admin);
        weeklyReport.setReportType("WEEKLY"); weeklyReport.setReportFormat("PDF");
        weeklyReport.setStartDate(LocalDate.now().minusDays(7));
        weeklyReport.setEndDate(LocalDate.now());
        weeklyReport.setReportTitle("Reporte Semanal");
        weeklyReport.setGenerationDate(LocalDateTime.now());
        weeklyReport.setIncludeCharts(true);

        monthlyReport = new Report(); monthlyReport.setId(2L);
        monthlyReport.setUser(student); monthlyReport.setCreatedBy(admin);
        monthlyReport.setReportType("MONTHLY"); monthlyReport.setReportFormat("PDF");
        monthlyReport.setStartDate(LocalDate.now().withDayOfMonth(1));
        monthlyReport.setEndDate(LocalDate.now());
        monthlyReport.setReportTitle("Reporte Mensual");
        monthlyReport.setGenerationDate(LocalDateTime.now().minusHours(2));
        monthlyReport.setIncludeCharts(false);
    }

    // generate()
    @Nested @DisplayName("generate()")
    class GenerateTests {

        @Test @DisplayName("✅ Genera reporte WEEKLY correctamente")
        void generate_Weekly_Success() {
            LocalDate from = LocalDate.now().minusDays(7);
            LocalDate to   = LocalDate.now();

            when(userRepository.findById(1L)).thenReturn(Optional.of(student));
            when(userRepository.findById(2L)).thenReturn(Optional.of(admin));
            when(reportRepository.save(any())).thenAnswer(inv -> {
                Report r = inv.getArgument(0); r.setId(99L); return r;
            });

            Report result = reportService.generate(1L, 2L, "WEEKLY", from, to, true);

            assertThat(result.getId()).isEqualTo(99L);
            assertThat(result.getUser()).isEqualTo(student);
            assertThat(result.getCreatedBy()).isEqualTo(admin);
            assertThat(result.getReportType()).isEqualTo("WEEKLY");
            assertThat(result.getReportFormat()).isEqualTo("PDF");
            assertThat(result.getIncludeCharts()).isTrue();
            assertThat(result.getGenerationDate()).isNotNull();
            assertThat(result.getFileUrl()).contains("WEEKLY");
        }

        @Test @DisplayName("✅ Tipo PROGRESS por defecto si viene null")
        void generate_NullType_DefaultsProgress() {
            LocalDate from = LocalDate.now().minusDays(3);
            LocalDate to   = LocalDate.now();

            when(userRepository.findById(1L)).thenReturn(Optional.of(student));
            when(userRepository.findById(2L)).thenReturn(Optional.of(admin));
            when(reportRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

            Report result = reportService.generate(1L, 2L, null, from, to, false);
            assertThat(result.getReportType()).isEqualTo("PROGRESS");
        }

        @Test @DisplayName("✅ Título difiere según el tipo de reporte")
        void generate_TitleVariesByType() {
            LocalDate from = LocalDate.now().minusDays(7);
            LocalDate to   = LocalDate.now();

            when(userRepository.findById(1L)).thenReturn(Optional.of(student));
            when(userRepository.findById(2L)).thenReturn(Optional.of(admin));
            when(reportRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

            Report weekly  = reportService.generate(1L, 2L, "WEEKLY", from, to, true);
            Report monthly = reportService.generate(1L, 2L, "MONTHLY", from, to, false);
            Report exercise = reportService.generate(1L, 2L, "EXERCISE", from, to, false);

            assertThat(weekly.getReportTitle()).containsIgnoringCase("semanal");
            assertThat(monthly.getReportTitle()).containsIgnoringCase("mensual");
            assertThat(exercise.getReportTitle()).containsIgnoringCase("ejercicio");
        }

        @Test @DisplayName("❌ startDate posterior a endDate lanza excepción")
        void generate_InvalidDateRange_Throws() {
            LocalDate from = LocalDate.now();
            LocalDate to   = LocalDate.now().minusDays(1);

            assertThatThrownBy(() ->
                    reportService.generate(1L, 2L, "PROGRESS", from, to, false))
                    .isInstanceOf(RuntimeException.class)
                    .hasMessageContaining("posterior");
        }

        @Test @DisplayName("❌ Usuario no encontrado lanza excepción")
        void generate_UserNotFound_Throws() {
            when(userRepository.findById(99L)).thenReturn(Optional.empty());
            assertThatThrownBy(() ->
                    reportService.generate(99L, 2L, "WEEKLY",
                            LocalDate.now().minusDays(7), LocalDate.now(), true))
                    .isInstanceOf(RuntimeException.class).hasMessage("Usuario no encontrado");
        }

        @Test @DisplayName("❌ Generador no encontrado lanza excepción")
        void generate_GeneratorNotFound_Throws() {
            when(userRepository.findById(1L)).thenReturn(Optional.of(student));
            when(userRepository.findById(99L)).thenReturn(Optional.empty());
            assertThatThrownBy(() ->
                    reportService.generate(1L, 99L, "WEEKLY",
                            LocalDate.now().minusDays(7), LocalDate.now(), true))
                    .isInstanceOf(RuntimeException.class).hasMessage("Usuario generador no encontrado");
        }

        @Test @DisplayName("✅ fileUrl contiene userId y tipo del reporte")
        void generate_FileUrl_ContainsUserIdAndType() {
            when(userRepository.findById(1L)).thenReturn(Optional.of(student));
            when(userRepository.findById(2L)).thenReturn(Optional.of(admin));
            when(reportRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

            Report result = reportService.generate(1L, 2L, "MONTHLY",
                    LocalDate.now().minusDays(30), LocalDate.now(), false);

            assertThat(result.getFileUrl()).contains("1").contains("MONTHLY");
        }
    }

    // CRUD Read / Delete
    @Nested @DisplayName("Consultas y CRUD")
    class CrudQueryTests {

        @Test @DisplayName("✅ findById retorna reporte existente")
        void findById_Found() {
            when(reportRepository.findById(1L)).thenReturn(Optional.of(weeklyReport));
            assertThat(reportService.findById(1L)).isPresent();
        }

        @Test @DisplayName("❌ findById retorna vacío si no existe")
        void findById_Empty() {
            when(reportRepository.findById(99L)).thenReturn(Optional.empty());
            assertThat(reportService.findById(99L)).isEmpty();
        }

        @Test @DisplayName("✅ findAll retorna todos los reportes")
        void findAll() {
            when(reportRepository.findAll()).thenReturn(List.of(weeklyReport, monthlyReport));
            assertThat(reportService.findAll()).hasSize(2);
        }

        @Test @DisplayName("✅ findByUser filtra por usuario")
        void findByUser() {
            when(reportRepository.findByUserIdOrderByGenerationDateDesc(1L))
                    .thenReturn(List.of(weeklyReport, monthlyReport));
            assertThat(reportService.findByUser(1L)).hasSize(2);
        }

        @Test @DisplayName("✅ findByType filtra por tipo")
        void findByType() {
            when(reportRepository.findByReportType("WEEKLY")).thenReturn(List.of(weeklyReport));
            assertThat(reportService.findByType("WEEKLY")).hasSize(1)
                    .allMatch(r -> "WEEKLY".equals(r.getReportType()));
        }

        @Test @DisplayName("✅ findByUserSince filtra desde una fecha")
        void findByUserSince() {
            LocalDate from = LocalDate.now().minusDays(10);
            when(reportRepository.findByUserIdAndStartDateGreaterThanEqual(1L, from))
                    .thenReturn(List.of(weeklyReport));
            assertThat(reportService.findByUserSince(1L, from)).hasSize(1);
        }

        @Test @DisplayName("✅ delete() elimina reporte existente")
        void delete_Success() {
            when(reportRepository.existsById(1L)).thenReturn(true);
            doNothing().when(reportRepository).deleteById(1L);
            reportService.delete(1L);
            verify(reportRepository).deleteById(1L);
        }

        @Test @DisplayName("❌ delete() id inexistente lanza excepción")
        void delete_NotFound() {
            when(reportRepository.existsById(99L)).thenReturn(false);
            assertThatThrownBy(() -> reportService.delete(99L))
                    .isInstanceOf(RuntimeException.class).hasMessage("Reporte no encontrado");
        }
    }
}