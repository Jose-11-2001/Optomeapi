package com.example.Optomeapi.dto.response;

import lombok.Data;
import java.util.List;

@Data
public class DiseaseResponse {
    private Long id;
    private String name;
    private String description;
    private List<String> symptoms;
    private List<String> signs;
    private com.example.Optomeapi.enums.Severity severity;
    private String treatment;
    private List<String> riskFactors;
}