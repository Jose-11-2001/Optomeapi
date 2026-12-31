package com.example.Optomeapi.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MedicationDto {

    private Long id;
    private String name;
    private String dosage;
    private String frequency;
    private String duration;
    private String instructions;
}