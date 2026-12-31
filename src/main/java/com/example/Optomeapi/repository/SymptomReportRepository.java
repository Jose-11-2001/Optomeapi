package com.example.Optomeapi.repository;

import com.example.Optomeapi.entity.SymptomReport;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SymptomReportRepository extends JpaRepository<SymptomReport, Long> {

    List<SymptomReport> findByPatientId(Long patientId);
}