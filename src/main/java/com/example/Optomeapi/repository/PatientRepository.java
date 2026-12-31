package com.example.Optomeapi.repository;

import com.example.Optomeapi.entity.Appointment;
import com.example.Optomeapi.entity.Patient;
import com.example.Optomeapi.entity.Prescription;
import com.example.Optomeapi.entity.SymptomReport;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PatientRepository extends JpaRepository<Patient, Long> {

    /** Find the patient row for a given user_id (matches User entity's id). */
    Optional<Patient> findByUserId(Long userId);

    // AppointmentRepository.java
    List<Appointment> findByPatientId(Long patientId);

    // PrescriptionRepository.java
    List<Prescription> findByPatientId(Long patientId);

    // SymptomReportRepository.java
    List<SymptomReport> findByPatientId(Long patientId);

    /** If you still want email-based lookups anywhere else. */
    Optional<Patient> findByUser_Email(String email);
}