package com.portfolio.medicare.controller;

import com.portfolio.medicare.model.Appointment;
import com.portfolio.medicare.repository.AppointmentRepository;
import com.portfolio.medicare.repository.PatientRepository;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Map;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {
    private final PatientRepository patients;
    private final AppointmentRepository appointments;

    public DashboardController(PatientRepository patients, AppointmentRepository appointments) {
        this.patients = patients;
        this.appointments = appointments;
    }

    @GetMapping
    public Map<String, Long> summary() {
        LocalDate today = LocalDate.now();
        long todayAppointments = appointments.countByAppointmentDateBetween(
            today.atStartOfDay(), today.plusDays(1).atStartOfDay().minusNanos(1));
        return Map.of(
            "totalPatients", patients.count(),
            "totalAppointments", appointments.count(),
            "bookedAppointments", appointments.countByStatus(Appointment.Status.BOOKED),
            "todayAppointments", todayAppointments
        );
    }
}
