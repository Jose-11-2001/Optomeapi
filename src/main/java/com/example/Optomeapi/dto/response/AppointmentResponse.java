package com.example.Optomeapi.dto.response;

import lombok.Data;

@Data
public class AppointmentResponse {
    private Long id;
    private Long patientId;
    private String patientName;
    private Long doctorId;
    private String doctorName;
    private java.time.LocalDate date;
    private java.time.LocalTime time;
    private com.example.Optomeapi.enums.AppointmentStatus status;
    private String reason;
    private String notes;
    private java.time.LocalDateTime createdAt;
}