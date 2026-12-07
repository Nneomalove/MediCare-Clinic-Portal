package com.portfolio.medicare.controller;

import com.portfolio.medicare.dto.PatientRequest;
import com.portfolio.medicare.model.Patient;
import com.portfolio.medicare.repository.PatientRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;

@RestController
@RequestMapping("/api/patients")
public class PatientController {
    private final PatientRepository patients;

    public PatientController(PatientRepository patients) { this.patients = patients; }

    @GetMapping
    public List<Patient> list(@RequestParam(defaultValue = "") String search) {
        if (search.isBlank()) return patients.findAll();
        return patients.findByFullNameContainingIgnoreCaseOrEmailContainingIgnoreCaseOrPhoneContaining(
            search, search, search);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Patient create(@Valid @RequestBody PatientRequest request) {
        if (patients.existsByEmailIgnoreCase(request.email())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "A patient with this email already exists");
        }
        Patient patient = new Patient();
        patient.setFullName(request.fullName().trim());
        patient.setEmail(request.email().trim().toLowerCase());
        patient.setPhone(request.phone().trim());
        patient.setDateOfBirth(request.dateOfBirth());
        return patients.save(patient);
    }
}
