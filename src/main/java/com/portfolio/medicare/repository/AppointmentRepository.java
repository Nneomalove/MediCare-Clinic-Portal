package com.portfolio.medicare.repository;

import com.portfolio.medicare.model.Appointment;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDateTime;
import java.util.List;

public interface AppointmentRepository extends JpaRepository<Appointment, Long> {
    List<Appointment> findAllByOrderByAppointmentDateAsc();
    long countByStatus(Appointment.Status status);
    long countByAppointmentDateBetween(LocalDateTime start, LocalDateTime end);
}
