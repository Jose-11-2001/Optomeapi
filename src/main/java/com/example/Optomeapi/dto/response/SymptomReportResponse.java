package com.example.Optomeapi.dto.response;

import lombok.Data;
import java.util.List;

@Data
public class SymptomReportResponse {
    private Long id;
    private Long patientId;
    private List<SymptomResponse> symptoms;
    private List<SignResponse> signs;
    private java.time.LocalDate onsetDate;
    private String description;
    private String status;
    private java.time.LocalDateTime createdAt;
    private java.time.LocalDateTime updatedAt;
}