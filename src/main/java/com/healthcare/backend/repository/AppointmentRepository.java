
package com.healthcare.backend.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.healthcare.backend.model.Appointment;

public interface AppointmentRepository extends JpaRepository<Appointment, Long> {

    // Find appointments by patient email
    List<Appointment> findByPatientEmail(String patientEmail);

}
