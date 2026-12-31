package com.example.Optomeapi.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "doctors")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Doctor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // One-to-one with User (matches findByUserId in DoctorRepository)
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    // ---- fields your DoctorRepository / DoctorService / Swagger need ----
    private String specialty;
    private String licenseNumber;

    // Used by DoctorRepository.findByIsActive / findByIdAndIsActive.
    // NOTE: field name must be `isActive` for the derived query to resolve.
    // If your field is named `active`, rename the repo methods to
    // findByActive / findByIdAndActive instead.
    private boolean isActive;

    // Used by PatientService.doctorDisplayName(doctor) -> d.getName().
    // If your Doctor stores firstName/lastName (like User), remove this
    // and change doctorDisplayName to concatenate them.
    private String name;

    // ---- relations used by DoctorProfileResponse / admin features ----
    @OneToMany(mappedBy = "doctor", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @Builder.Default
    private List<Qualification> qualifications = new ArrayList<>();

    @OneToMany(mappedBy = "doctor", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @Builder.Default
    private List<Experience> experiences = new ArrayList<>();

    @OneToOne(mappedBy = "doctor", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private Schedule schedule;
}