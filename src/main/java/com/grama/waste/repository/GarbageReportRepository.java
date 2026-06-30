package com.grama.waste.repository;

import com.grama.waste.entity.GarbageReport;
import com.grama.waste.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface GarbageReportRepository extends JpaRepository<GarbageReport, Long> {

    List<GarbageReport> findByCitizenOrderByCreatedAtDesc(User citizen);

    List<GarbageReport> findByCleanerOrderByCreatedAtDesc(User cleaner);

    List<GarbageReport> findByStatusOrderByCreatedAtDesc(GarbageReport.ReportStatus status);

    List<GarbageReport> findAllByOrderByCreatedAtDesc();

    @Query("SELECT r FROM GarbageReport r WHERE " +
           "(:location IS NULL OR LOWER(r.location) LIKE LOWER(CONCAT('%',:location,'%'))) AND " +
           "(:status IS NULL OR r.status = :status) " +
           "ORDER BY r.createdAt DESC")
    List<GarbageReport> searchReports(
        @Param("location") String location,
        @Param("status") GarbageReport.ReportStatus status
    );

    long countByStatus(GarbageReport.ReportStatus status);

    long countByCitizen(User citizen);

    List<GarbageReport> findTop5ByOrderByCreatedAtDesc();

    @Query("SELECT r FROM GarbageReport r WHERE r.cleaner = :cleaner AND r.status IN ('ASSIGNED','IN_PROGRESS') ORDER BY r.createdAt DESC")
    List<GarbageReport> findActiveByCleanerOrderByCreatedAtDesc(@Param("cleaner") User cleaner);
}
