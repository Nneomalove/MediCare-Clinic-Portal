package com.portfolio.medicare.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public record PatientRequest(
    @NotBlank(message = "Patient name is required") @Size(max = 100) String fullName,
    @NotBlank(message = "Email is required") @Email(message = "Enter a valid email") String email,
    @NotBlank(message = "Phone number is required") @Size(max = 20) String phone,
    @PastOrPresent(message = "Date of birth cannot be in the future") LocalDate dateOfBirth
) {}
