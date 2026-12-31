package com.example.Optomeapi.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "qualifications")
public class Qualification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String degree;
    private String institution;
    private Integer year;

    // REQUIRED — Doctor.qualifications is mappedBy = "doctor"
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "doctor_id", nullable = false)
    private Doctor doctor;

    // === CONSTRUCTORS ===
    public Qualification() {
    }

    // === GETTERS ===
    public Long getId() {
        return id;
    }

    public String getDegree() {
        return degree;
    }

    public String getInstitution() {
        return institution;
    }

    public Integer getYear() {
        return year;
    }

    public Doctor getDoctor() {
        return doctor;
    }

    // === SETTERS ===
    public void setId(Long id) {
        this.id = id;
    }

    public void setDegree(String degree) {
        this.degree = degree;
    }

    public void setInstitution(String institution) {
        this.institution = institution;
    }

    public void setYear(Integer year) {
        this.year = year;
    }

    public void setDoctor(Doctor doctor) {
        this.doctor = doctor;
    }
}