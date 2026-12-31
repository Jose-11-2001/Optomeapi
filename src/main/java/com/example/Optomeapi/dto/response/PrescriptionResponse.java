package com.example.Optomeapi.dto.response;

import lombok.Data;
import java.util.List;

@Data
public class PrescriptionResponse {
    private Long id;
    private Long doctorId;
    private String doctorName;
    private String date;
    private List<MedicationDto> medications;
    private String diagnosis;
    private String notes;
    private boolean active;
}