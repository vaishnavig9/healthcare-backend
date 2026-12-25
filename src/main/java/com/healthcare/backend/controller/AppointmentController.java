
package com.healthcare.backend.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.healthcare.backend.model.Appointment;
import com.healthcare.backend.repository.AppointmentRepository;

@RestController
@RequestMapping("/api/appointments")
@CrossOrigin(origins = "http://localhost:5173")
public class AppointmentController {

    private final AppointmentRepository appointmentRepository;

    public AppointmentController(
            AppointmentRepository appointmentRepository) {
        this.appointmentRepository = appointmentRepository;
    }

    // Book Appointment (Patient)
    @PostMapping("/book")
    public ResponseEntity<Appointment> bookAppointment(
            @RequestBody Appointment appointment,
            Authentication authentication) {

        String patientEmail = authentication.getName();

        appointment.setPatientEmail(patientEmail);
        appointment.setStatus("PENDING");

        Appointment savedAppointment =
                appointmentRepository.save(appointment);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(savedAppointment);
    }

    // Get All Appointments (Admin)
    @GetMapping
    public List<Appointment> getAllAppointments() {
        return appointmentRepository.findAll();
    }

    // Get Appointment By ID (Admin)
    @GetMapping("/{id}")
    public ResponseEntity<Appointment> getAppointmentById(
            @PathVariable Long id) {

        return appointmentRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // Get Logged-in Patient's Appointments
    @GetMapping("/patient/me")
    public List<Appointment> getPatientAppointments(
            Authentication authentication) {

        String patientEmail = authentication.getName();

        return appointmentRepository.findByPatientEmail(patientEmail);
    }

    // Cancel Appointment (Patient)
    @DeleteMapping("/patient/me/{id}")
    public ResponseEntity<String> cancelPatientAppointment(
            @PathVariable Long id,
            Authentication authentication) {

        return appointmentRepository.findById(id)
                .map(appointment -> {

                    if (!authentication.getName()
                            .equals(appointment.getPatientEmail())) {
                        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                                .body("You cannot cancel this appointment.");
                    }

                    if (!"PENDING".equalsIgnoreCase(
                            appointment.getStatus())) {
                        return ResponseEntity.badRequest()
                                .body("Only pending appointments can be cancelled.");
                    }

                    appointmentRepository.delete(appointment);

                    return ResponseEntity.ok(
                            "Appointment cancelled successfully.");
                })
                .orElse(ResponseEntity.notFound().build());
    }

    // Update Appointment Status (Admin)
    @PutMapping("/{id}/status")
    public ResponseEntity<Appointment> updateStatus(
            @PathVariable Long id,
            @RequestBody Appointment appointment) {

        return appointmentRepository.findById(id)
                .map(existingAppointment -> {

                    existingAppointment.setStatus(
                            appointment.getStatus());

                    Appointment updated =
                            appointmentRepository.save(existingAppointment);

                    return ResponseEntity.ok(updated);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    // Delete Appointment (Admin)
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteAppointment(
            @PathVariable Long id) {

        if (!appointmentRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        appointmentRepository.deleteById(id);

        return ResponseEntity.ok(
                "Appointment deleted successfully");
    }
}
