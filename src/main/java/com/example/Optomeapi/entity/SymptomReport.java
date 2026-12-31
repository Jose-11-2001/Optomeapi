package com.example.Optomeapi.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "symptom_reports")
@Getter
@Setter
@EntityListeners(AuditingEntityListener.class)
public class SymptomReport {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "patient_id", nullable = false)
    private Patient patient;

    // CHANGED: was List<String>. Swagger/frontend expect SymptomResponse[]
    // with full objects (id/name/description/type/commonCauses).
    @ManyToMany
    @JoinTable(name = "symptom_report_symptoms", joinColumns = @JoinColumn(name = "report_id"), inverseJoinColumns = @JoinColumn(name = "symptom_id"))
    private List<Symptom> symptoms = new ArrayList<>();

    // ADDED: Swagger/frontend SymptomReportResponse has signs[].
    @ManyToMany
    @JoinTable(name = "symptom_report_signs", joinColumns = @JoinColumn(name = "report_id"), inverseJoinColumns = @JoinColumn(name = "sign_id"))
    private List<Sign> signs = new ArrayList<>();

    // ADDED: frontend has onsetDate (ISO date string).
    private LocalDate onsetDate;

    // ADDED: frontend has description.
    @Column(length = 2000)
    private String description;

    // KEPT: your entity had these; harmless extras not in the frontend type.
    private String status;

    @CreatedDate
    @Column(updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    private LocalDateTime updatedAt;

    public SymptomReport() {
    }
}