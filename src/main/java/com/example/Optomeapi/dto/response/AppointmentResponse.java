package com.example.Optomeapi.dto.response;

import lombok.Data;

@Data
public class AppointmentResponse {
    private Long id;
    private Long patientId;
    private String patientName;
    private Long doctorId;
    private String doctorName;
    private String date;
    private String time;
    private String status;
    private String reason;
    private String notes;
    private String createdAt;
}