package com.portfolio.medicare.dto;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;

public record AppointmentRequest(
    @NotNull(message = "Choose a patient") Long patientId,
    @NotBlank(message = "Doctor name is required") String doctorName,
    @NotNull(message = "Choose an appointment date and time")
    @FutureOrPresent(message = "Appointment must be now or in the future") LocalDateTime appointmentDate,
    @NotBlank(message = "Appointment reason is required") @Size(max = 250) String reason
) {}
