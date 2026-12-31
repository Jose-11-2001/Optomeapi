package com.example.Optomeapi.dto.response;

import lombok.Data;
import java.util.List;

@Data
public class DiagnosisResponse {
    private Long patientId;
    private List<DiseaseResponse> possibleDiseases;
    private List<String> matchedSymptoms;
    private List<String> matchedSigns;
    private String recommendation;
    private String severity;
}