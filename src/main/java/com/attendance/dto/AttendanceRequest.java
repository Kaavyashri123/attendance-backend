package com.attendance.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalTime;

@Data
public class AttendanceRequest {
    @NotNull
    private LocalDate date;
    @NotBlank
    private String status;
    private LocalTime checkInTime;
    private LocalTime checkOutTime;
    private String notes;
}
