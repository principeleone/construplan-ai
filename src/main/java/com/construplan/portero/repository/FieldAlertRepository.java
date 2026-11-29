package com.construplan.portero.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.construplan.portero.model.entity.FieldAlert;
import com.construplan.portero.model.entity.FieldAlertStatus;

@Repository
public interface FieldAlertRepository extends JpaRepository<FieldAlert, Integer> {

    @Query("SELECT f FROM FieldAlert f " +
           "JOIN FETCH f.employee " +
           "LEFT JOIN FETCH f.dailyRecord " +
           "LEFT JOIN FETCH f.reportedBy " +
           "WHERE f.status = :status " +
           "ORDER BY f.createdAt DESC")
    List<FieldAlert> findByStatusOrderByCreatedAtDesc(@Param("status") FieldAlertStatus status);

    @Query("SELECT f FROM FieldAlert f " +
           "JOIN FETCH f.employee " +
           "LEFT JOIN FETCH f.dailyRecord " +
           "LEFT JOIN FETCH f.reportedBy " +
           "LEFT JOIN FETCH f.attendedBy " +
           "ORDER BY f.createdAt DESC")
    List<FieldAlert> findAllWithDetailsOrderByCreatedAtDesc();

    long countByStatus(FieldAlertStatus status);

    boolean existsByEmployee_IdEmpleadoAndDateAndStatus(Integer employeeId, LocalDate date, FieldAlertStatus status);

    List<FieldAlert> findByEmployee_IdEmpleadoAndDateAndStatus(Integer employeeId, LocalDate date, FieldAlertStatus status);
}
