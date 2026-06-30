package com.grama.waste.service;

import com.grama.waste.entity.*;
import com.grama.waste.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class GarbageReportService {

    private final GarbageReportRepository reportRepository;
    private final VehicleRepository vehicleRepository;
    private final NotificationService notificationService;
    private final FileStorageService fileStorageService;

    public GarbageReport submitComplaint(GarbageReport report, MultipartFile image) throws IOException {
        if (image != null && !image.isEmpty()) {
            String path = fileStorageService.storeComplaintImage(image);
            report.setComplaintImage(path);
        }
        report.setStatus(GarbageReport.ReportStatus.PENDING);
        GarbageReport saved = reportRepository.save(report);
        notificationService.notifyComplaintSubmitted(saved);
        return saved;
    }

    public GarbageReport assignToCleanerAndVehicle(Long reportId, Long cleanerId, Long vehicleId, String adminNotes, UserService userService) {
        GarbageReport report = findById(reportId);
        if (cleanerId != null) {
            userService.findById(cleanerId).ifPresent(report::setCleaner);
        }
        if (vehicleId != null) {
            vehicleRepository.findById(vehicleId).ifPresent(v -> {
                report.setVehicle(v);
                v.setStatus(Vehicle.VehicleStatus.ASSIGNED);
                vehicleRepository.save(v);
            });
        }
        report.setStatus(GarbageReport.ReportStatus.ASSIGNED);
        report.setAssignedAt(LocalDateTime.now());
        if (adminNotes != null) report.setAdminNotes(adminNotes);
        GarbageReport saved = reportRepository.save(report);
        notificationService.notifyCleanerAssigned(saved);
        return saved;
    }

    public GarbageReport updateStatusByCleanerToInProgress(Long reportId, String notes) {
        GarbageReport report = findById(reportId);
        report.setStatus(GarbageReport.ReportStatus.IN_PROGRESS);
        if (notes != null) report.setCleanerNotes(notes);
        GarbageReport saved = reportRepository.save(report);
        notificationService.notifyWorkStarted(saved);
        return saved;
    }

    public GarbageReport completeReport(Long reportId, MultipartFile completionImage, String notes) throws IOException {
        GarbageReport report = findById(reportId);
        if (completionImage != null && !completionImage.isEmpty()) {
            String path = fileStorageService.storeCompletionImage(completionImage);
            report.setCompletionImage(path);
        }
        report.setStatus(GarbageReport.ReportStatus.COMPLETED);
        report.setCompletedAt(LocalDateTime.now());
        if (notes != null) report.setCleanerNotes(notes);
        if (report.getVehicle() != null) {
            report.getVehicle().setStatus(Vehicle.VehicleStatus.AVAILABLE);
            vehicleRepository.save(report.getVehicle());
        }
        GarbageReport saved = reportRepository.save(report);
        notificationService.notifyCompleted(saved);
        return saved;
    }

    public GarbageReport rejectReport(Long reportId, String adminNotes) {
        GarbageReport report = findById(reportId);
        report.setStatus(GarbageReport.ReportStatus.REJECTED);
        if (adminNotes != null) report.setAdminNotes(adminNotes);
        return reportRepository.save(report);
    }

    public GarbageReport updateReport(Long reportId, String description, String location, String adminNotes) {
        GarbageReport report = findById(reportId);
        if (description != null) report.setDescription(description);
        if (location != null) report.setLocation(location);
        if (adminNotes != null) report.setAdminNotes(adminNotes);
        return reportRepository.save(report);
    }

    public void deleteReport(Long id) {
        GarbageReport report = findById(id);
        fileStorageService.deleteFile(report.getComplaintImage());
        fileStorageService.deleteFile(report.getCompletionImage());
        reportRepository.deleteById(id);
    }

    public GarbageReport findById(Long id) {
        return reportRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Report not found: " + id));
    }

    public List<GarbageReport> findAll() {
        return reportRepository.findAllByOrderByCreatedAtDesc();
    }

    public List<GarbageReport> findByCitizen(User citizen) {
        return reportRepository.findByCitizenOrderByCreatedAtDesc(citizen);
    }

    public List<GarbageReport> findByCleaner(User cleaner) {
        return reportRepository.findByCleanerOrderByCreatedAtDesc(cleaner);
    }

    public List<GarbageReport> findActiveForCleaner(User cleaner) {
        return reportRepository.findActiveByCleanerOrderByCreatedAtDesc(cleaner);
    }

    public List<GarbageReport> search(String location, GarbageReport.ReportStatus status) {
        return reportRepository.searchReports(location, status);
    }

    public List<GarbageReport> findRecent() {
        return reportRepository.findTop5ByOrderByCreatedAtDesc();
    }

    public long countByStatus(GarbageReport.ReportStatus status) {
        return reportRepository.countByStatus(status);
    }

    public long countAll() {
        return reportRepository.count();
    }

    public long countByCitizen(User citizen) {
        return reportRepository.countByCitizen(citizen);
    }
}
