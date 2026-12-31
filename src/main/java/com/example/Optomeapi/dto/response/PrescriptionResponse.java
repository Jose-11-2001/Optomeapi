package com.example.Optomeapi.dto.response;

import lombok.Data;
import java.util.List;

@Data
public class PrescriptionResponse {
    private Long id;
    private Long doctorId;
    private String doctorName;
    private java.time.LocalDate date;
    private List<com.example.Optomeapi.entity.Medication> medications;
    private String diagnosis;
    private String notes;
    private boolean active;
}