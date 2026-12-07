package com.portfolio.medicare.controller;

import com.portfolio.medicare.dto.AppointmentRequest;
import com.portfolio.medicare.model.Appointment;
import com.portfolio.medicare.model.Patient;
import com.portfolio.medicare.repository.AppointmentRepository;
import com.portfolio.medicare.repository.PatientRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/appointments")
public class AppointmentController {
    private final AppointmentRepository appointments;
    private final PatientRepository patients;

    public AppointmentController(AppointmentRepository appointments, PatientRepository patients) {
        this.appointments = appointments;
        this.patients = patients;
    }

    @GetMapping
    public List<Appointment> list() {
        return appointments.findAllByOrderByAppointmentDateAsc();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Appointment create(@Valid @RequestBody AppointmentRequest request) {
        Patient patient = patients.findById(request.patientId())
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Patient not found"));
        Appointment appointment = new Appointment();
        appointment.setPatient(patient);
        appointment.setDoctorName(request.doctorName().trim());
        appointment.setAppointmentDate(request.appointmentDate());
        appointment.setReason(request.reason().trim());
        return appointments.save(appointment);
    }

    @PatchMapping("/{id}/status")
    public Appointment updateStatus(@PathVariable Long id, @RequestBody Map<String, String> body) {
        Appointment appointment = appointments.findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Appointment not found"));
        try {
            appointment.setStatus(Appointment.Status.valueOf(body.getOrDefault("status", "").toUpperCase()));
        } catch (IllegalArgumentException ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Status must be BOOKED, COMPLETED or CANCELLED");
        }
        return appointments.save(appointment);
    }
}
