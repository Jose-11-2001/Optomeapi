package com.example.Optomeapi.service;

import com.example.Optomeapi.dto.request.BookAppointmentRequest;
import com.example.Optomeapi.dto.request.CreateSymptomReportRequest;
import com.example.Optomeapi.dto.request.DiagnoseRequest;
import com.example.Optomeapi.dto.request.PatientRequest;
import com.example.Optomeapi.dto.request.UpdateSymptomReportRequest;
import com.example.Optomeapi.dto.response.AppointmentResponse;
import com.example.Optomeapi.dto.response.DiseaseResponse;
import com.example.Optomeapi.dto.response.DiagnosisResponse;
import com.example.Optomeapi.dto.response.MedicationDto;
import com.example.Optomeapi.dto.response.PatientResponse;
import com.example.Optomeapi.dto.response.PrescriptionResponse;
import com.example.Optomeapi.dto.response.SignResponse;
import com.example.Optomeapi.dto.response.SymptomReportResponse;
import com.example.Optomeapi.dto.response.SymptomResponse;
import com.example.Optomeapi.entity.Appointment;
import com.example.Optomeapi.entity.Disease;
import com.example.Optomeapi.entity.Doctor;
import com.example.Optomeapi.entity.Patient;
import com.example.Optomeapi.entity.Prescription;
import com.example.Optomeapi.entity.Sign;
import com.example.Optomeapi.entity.Symptom;
import com.example.Optomeapi.entity.SymptomReport;
import com.example.Optomeapi.enums.AppointmentStatus;
import com.example.Optomeapi.repository.AppointmentRepository;
import com.example.Optomeapi.repository.DiseaseRepository;
import com.example.Optomeapi.repository.DoctorRepository;
import com.example.Optomeapi.repository.PatientRepository;
import com.example.Optomeapi.repository.PrescriptionRepository;
import com.example.Optomeapi.repository.SignRepository;
import com.example.Optomeapi.repository.SymptomReportRepository;
import com.example.Optomeapi.repository.SymptomRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
public class PatientService {

    private final PatientRepository patientRepository;
    private final AppointmentRepository appointmentRepository;
    private final PrescriptionRepository prescriptionRepository;
    private final DiseaseRepository diseaseRepository;
    private final SymptomRepository symptomRepository;
    private final SignRepository signRepository;
    private final SymptomReportRepository symptomReportRepository;
    private final DoctorRepository doctorRepository;

    public PatientService(
            PatientRepository patientRepository,
            AppointmentRepository appointmentRepository,
            PrescriptionRepository prescriptionRepository,
            DiseaseRepository diseaseRepository,
            SymptomRepository symptomRepository,
            SignRepository signRepository,
            SymptomReportRepository symptomReportRepository,
            DoctorRepository doctorRepository) {
        this.patientRepository = patientRepository;
        this.appointmentRepository = appointmentRepository;
        this.prescriptionRepository = prescriptionRepository;
        this.diseaseRepository = diseaseRepository;
        this.symptomRepository = symptomRepository;
        this.signRepository = signRepository;
        this.symptomReportRepository = symptomReportRepository;
        this.doctorRepository = doctorRepository;
    }

    // ---- CRUD ----
    public PatientResponse createPatient(PatientRequest request) {
        Patient patient = mapToEntity(request);
        return mapToResponse(patientRepository.save(patient));
    }

    public PatientResponse getPatientById(Long id) {
        return mapToResponse(findPatient(id));
    }

    public List<PatientResponse> getAllPatients() {
        return patientRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public PatientResponse updatePatient(Long id, PatientRequest request) {
        Patient patient = findPatient(id);
        patient.setFirstName(request.getFirstName());
        patient.setLastName(request.getLastName());
        patient.setEmail(request.getEmail());
        patient.setPhoneNumber(request.getPhoneNumber());
        patient.setDateOfBirth(request.getDateOfBirth());
        patient.setGender(request.getGender());
        return mapToResponse(patientRepository.save(patient));
    }

    public void deletePatient(Long id) {
        if (!patientRepository.existsById(id)) {
            throw new RuntimeException("Patient not found with id: " + id);
        }
        patientRepository.deleteById(id);
    }

    // ---- profile aliases ----
    public PatientResponse getProfile(Long patientId) {
        return getPatientById(patientId);
    }

    public PatientResponse updateProfile(Long patientId, PatientRequest request) {
        return updatePatient(patientId, request);
    }

    // ---- JWT -> patient id resolution ----
    public Long findIdByUserEmail(String email) {
        return patientRepository.findByUser_Email(email)
                .orElseThrow(() -> new RuntimeException(
                        "Patient profile not found for user: " + email))
                .getId();
    }

    // ---- appointments ----
    public List<AppointmentResponse> getAppointments(Long patientId) {
        return appointmentRepository.findByPatientId(patientId).stream()
                .map(this::mapAppointment)
                .collect(Collectors.toList());
    }

    public AppointmentResponse getAppointment(Long patientId, Long appointmentId) {
        Appointment appt = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new RuntimeException("Appointment not found: " + appointmentId));
        if (!Objects.equals(appt.getPatient().getId(), patientId)) {
            throw new RuntimeException("Appointment does not belong to this patient");
        }
        return mapAppointment(appt);
    }

    @Transactional
    public AppointmentResponse bookAppointment(Long patientId, BookAppointmentRequest request) {
        Patient patient = findPatient(patientId);

        // Resolve the Doctor relation from the request's doctorId.
        Doctor doctor = doctorRepository.findById(request.getDoctorId())
                .orElseThrow(() -> new RuntimeException("Doctor not found: " + request.getDoctorId()));

        Appointment appt = new Appointment();
        appt.setPatient(patient);
        appt.setDoctor(doctor);
        appt.setDate(LocalDate.parse(request.getDate()));
        appt.setTime(LocalTime.parse(request.getTime()));
        appt.setReason(request.getReason());
        appt.setNotes(request.getNotes());
        appt.setStatus(AppointmentStatus.SCHEDULED);

        return mapAppointment(appointmentRepository.save(appt));
    }

    @Transactional
    public void cancelAppointment(Long appointmentId) {
        Appointment appt = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new RuntimeException("Appointment not found: " + appointmentId));
        appt.setStatus(AppointmentStatus.CANCELLED);
        appointmentRepository.save(appt);
    }

    // ---- prescriptions ----
    public List<PrescriptionResponse> getPrescriptions(Long patientId) {
        return prescriptionRepository.findByPatientId(patientId).stream()
                .map(this::mapPrescription)
                .collect(Collectors.toList());
    }

    public PrescriptionResponse getPrescription(Long patientId, Long prescriptionId) {
        Prescription p = prescriptionRepository.findById(prescriptionId)
                .orElseThrow(() -> new RuntimeException("Prescription not found: " + prescriptionId));
        if (!Objects.equals(p.getPatient().getId(), patientId)) {
            throw new RuntimeException("Prescription does not belong to this patient");
        }
        return mapPrescription(p);
    }

    // ---- diseases / diagnosis ----
    public List<DiseaseResponse> getDiseases() {
        return diseaseRepository.findAll().stream()
                .map(this::mapDisease)
                .collect(Collectors.toList());
    }

    public DiseaseResponse getDisease(Long id) {
        return mapDisease(diseaseRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Disease not found: " + id)));
    }

    public DiagnosisResponse runDiagnose(DiagnoseRequest request) {
        List<Symptom> symptoms = request.getSymptomIds() == null
                ? Collections.emptyList()
                : symptomRepository.findAllById(request.getSymptomIds());
        List<Sign> signs = request.getSignIds() == null
                ? Collections.emptyList()
                : signRepository.findAllById(request.getSignIds());

        List<String> symptomNames = symptoms.stream().map(Symptom::getName).collect(Collectors.toList());
        List<String> signNames = signs.stream().map(Sign::getName).collect(Collectors.toList());

        List<Disease> all = new ArrayList<>(diseaseRepository.findAll());
        all.sort((a, b) -> Integer.compare(
                scoreDisease(b, symptomNames, signNames),
                scoreDisease(a, symptomNames, signNames)));

        List<DiseaseResponse> top = all.stream()
                .filter(d -> scoreDisease(d, symptomNames, signNames) > 0)
                .limit(3)
                .map(this::mapDisease)
                .collect(Collectors.toList());

        DiagnosisResponse resp = new DiagnosisResponse();
        resp.setPatientId(request.getPatientId());
        resp.setPossibleDiseases(top);
        resp.setMatchedSymptoms(symptomNames);
        resp.setMatchedSigns(signNames);
        resp.setRecommendation(top.isEmpty()
                ? "No matching disease found. Please consult a doctor."
                : "Based on your symptoms/signs, the listed conditions are most likely. Please consult a doctor for confirmation.");
        resp.setSeverity(top.isEmpty() ? "UNKNOWN" : top.get(0).getSeverity());
        return resp;
    }

    private int scoreDisease(Disease d, List<String> symptomNames, List<String> signNames) {
        int score = 0;
        if (d.getSymptoms() != null) {
            for (Symptom s : d.getSymptoms()) {
                if (symptomNames.contains(s.getName()))
                    score++;
            }
        }
        if (d.getSigns() != null) {
            for (Sign s : d.getSigns()) {
                if (signNames.contains(s.getName()))
                    score++;
            }
        }
        return score;
    }

    // ---- symptom reports ----
    public List<SymptomReportResponse> getSymptomReports(Long patientId) {
        return symptomReportRepository.findByPatientId(patientId).stream()
                .map(this::mapSymptomReport)
                .collect(Collectors.toList());
    }

    public SymptomReportResponse getSymptomReport(Long patientId, Long reportId) {
        SymptomReport report = symptomReportRepository.findById(reportId)
                .orElseThrow(() -> new RuntimeException("Symptom report not found: " + reportId));
        if (!Objects.equals(report.getPatient().getId(), patientId)) {
            throw new RuntimeException("Symptom report does not belong to this patient");
        }
        return mapSymptomReport(report);
    }

    @Transactional
    public SymptomReportResponse createSymptomReport(CreateSymptomReportRequest request) {
        Patient patient = findPatient(request.getPatientId());

        SymptomReport report = new SymptomReport();
        report.setPatient(patient);
        report.setSymptoms(request.getSymptomIds() == null
                ? new ArrayList<>()
                : symptomRepository.findAllById(request.getSymptomIds()));
        report.setSigns(request.getSignIds() == null
                ? new ArrayList<>()
                : signRepository.findAllById(request.getSignIds()));
        report.setOnsetDate(request.getOnsetDate() == null
                ? null
                : LocalDate.parse(request.getOnsetDate()));
        report.setDescription(request.getDescription());
        report.setStatus("SUBMITTED");

        return mapSymptomReport(symptomReportRepository.save(report));
    }

    @Transactional
    public SymptomReportResponse updateSymptomReport(Long reportId, UpdateSymptomReportRequest request) {
        SymptomReport report = symptomReportRepository.findById(reportId)
                .orElseThrow(() -> new RuntimeException("Symptom report not found: " + reportId));

        if (request.getSymptomIds() != null) {
            report.setSymptoms(symptomRepository.findAllById(request.getSymptomIds()));
        }
        if (request.getSignIds() != null) {
            report.setSigns(signRepository.findAllById(request.getSignIds()));
        }
        if (request.getOnsetDate() != null) {
            report.setOnsetDate(LocalDate.parse(request.getOnsetDate()));
        }
        if (request.getDescription() != null) {
            report.setDescription(request.getDescription());
        }
        if (request.getStatus() != null) {
            report.setStatus(request.getStatus());
        }
        return mapSymptomReport(symptomReportRepository.save(report));
    }

    @Transactional
    public void deleteSymptomReport(Long reportId) {
        if (!symptomReportRepository.existsById(reportId)) {
            throw new RuntimeException("Symptom report not found: " + reportId);
        }
        symptomReportRepository.deleteById(reportId);
    }

    // ---- helpers ----
    private Patient findPatient(Long id) {
        return patientRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Patient not found with id: " + id));
    }

    private Patient mapToEntity(PatientRequest dto) {
        Patient patient = new Patient();
        patient.setFirstName(dto.getFirstName());
        patient.setLastName(dto.getLastName());
        patient.setEmail(dto.getEmail());
        patient.setPhoneNumber(dto.getPhoneNumber());
        patient.setDateOfBirth(dto.getDateOfBirth());
        patient.setGender(dto.getGender());
        return patient;
    }

    private PatientResponse mapToResponse(Patient patient) {
        return new PatientResponse(
                patient.getId(),
                patient.getFirstName(),
                patient.getLastName(),
                patient.getEmail(),
                patient.getPhoneNumber(),
                patient.getDateOfBirth(),
                patient.getGender());
    }

    private AppointmentResponse mapAppointment(Appointment a) {
        AppointmentResponse r = new AppointmentResponse();
        r.setId(a.getId());
        if (a.getPatient() != null) {
            r.setPatientId(a.getPatient().getId());
            r.setPatientName(a.getPatient().getFirstName() + " " + a.getPatient().getLastName());
        }
        if (a.getDoctor() != null) {
            r.setDoctorId(a.getDoctor().getId());
            r.setDoctorName(doctorDisplayName(a.getDoctor()));
        }
        r.setDate(a.getDate() == null ? null : a.getDate().toString());
        r.setTime(a.getTime() == null ? null : a.getTime().toString());
        r.setStatus(a.getStatus() == null ? null : a.getStatus().name());
        r.setReason(a.getReason());
        r.setNotes(a.getNotes());
        r.setCreatedAt(a.getCreatedAt() == null ? null : a.getCreatedAt().toString());
        return r;
    }

    private PrescriptionResponse mapPrescription(Prescription p) {
        PrescriptionResponse r = new PrescriptionResponse();
        r.setId(p.getId());
        if (p.getDoctor() != null) {
            r.setDoctorId(p.getDoctor().getId());
            r.setDoctorName(doctorDisplayName(p.getDoctor()));
        }
        r.setDate(p.getDate() == null ? null : p.getDate().toString());
        r.setMedications(p.getMedications() == null
                ? Collections.emptyList()
                : p.getMedications().stream().map(m -> {
                    MedicationDto dto = new MedicationDto();
                    dto.setId(m.getId());
                    dto.setName(m.getName());
                    dto.setDosage(m.getDosage());
                    dto.setFrequency(m.getFrequency());
                    dto.setDuration(m.getDuration());
                    dto.setInstructions(m.getInstructions());
                    return dto;
                }).collect(Collectors.toList()));
        r.setDiagnosis(p.getDiagnosis());
        r.setNotes(p.getNotes());
        r.setActive(p.isActive());
        return r;
    }

    private DiseaseResponse mapDisease(Disease d) {
        DiseaseResponse r = new DiseaseResponse();
        r.setId(d.getId());
        r.setName(d.getName());
        r.setDescription(d.getDescription());
        r.setSymptoms(d.getSymptoms() == null
                ? Collections.emptyList()
                : d.getSymptoms().stream().map(Symptom::getName).collect(Collectors.toList()));
        r.setSigns(d.getSigns() == null
                ? Collections.emptyList()
                : d.getSigns().stream().map(Sign::getName).collect(Collectors.toList()));
        r.setSeverity(d.getSeverity() == null ? null : d.getSeverity().name());
        r.setTreatment(d.getTreatment());
        r.setRiskFactors(d.getRiskFactors());
        return r;
    }

    private SymptomReportResponse mapSymptomReport(SymptomReport report) {
        SymptomReportResponse r = new SymptomReportResponse();
        r.setId(report.getId());
        r.setPatientId(report.getPatient() == null ? null : report.getPatient().getId());
        r.setSymptoms(report.getSymptoms() == null
                ? Collections.emptyList()
                : report.getSymptoms().stream().map(this::mapSymptom).collect(Collectors.toList()));
        r.setSigns(report.getSigns() == null
                ? Collections.emptyList()
                : report.getSigns().stream().map(this::mapSign).collect(Collectors.toList()));
        r.setOnsetDate(report.getOnsetDate() == null ? null : report.getOnsetDate().toString());
        r.setDescription(report.getDescription());
        r.setStatus(report.getStatus());
        r.setCreatedAt(report.getCreatedAt() == null ? null : report.getCreatedAt().toString());
        r.setUpdatedAt(report.getUpdatedAt() == null ? null : report.getUpdatedAt().toString());
        return r;
    }

    private SymptomResponse mapSymptom(Symptom s) {
        SymptomResponse r = new SymptomResponse();
        r.setId(s.getId());
        r.setName(s.getName());
        r.setDescription(s.getDescription());
        r.setType(s.getType());
        r.setCommonCauses(s.getCommonCauses());
        return r;
    }

    private SignResponse mapSign(Sign s) {
        SignResponse r = new SignResponse();
        r.setId(s.getId());
        r.setName(s.getName());
        r.setDescription(s.getDescription());
        r.setCategory(s.getCategory());
        r.setSeverityIndicator(s.getSeverityIndicator());
        return r;
    }

    /**
     * Doctor display name. Adjust if your Doctor entity uses firstName/lastName
     * instead of a single name field.
     */
    private String doctorDisplayName(Doctor d) {
        return d.getName();
    }
}