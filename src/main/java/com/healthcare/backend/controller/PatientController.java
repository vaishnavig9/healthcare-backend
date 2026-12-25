
package com.healthcare.backend.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import com.healthcare.backend.model.Patient;
import com.healthcare.backend.repository.PatientRepository;

@RestController
@RequestMapping("/api/patients")
@CrossOrigin(origins = "http://localhost:5173")
public class PatientController {

    private final PatientRepository patientRepository;
    private final PasswordEncoder passwordEncoder;

    public PatientController(
            PatientRepository patientRepository,
            PasswordEncoder passwordEncoder) {

        this.patientRepository = patientRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // 1. Register New Patient
    @PostMapping("/register")
    public ResponseEntity<?> registerPatient(@RequestBody Patient patient) {

        if (patientRepository.existsByEmail(patient.getEmail())) {
            return ResponseEntity
                    .status(HttpStatus.CONFLICT)
                    .body("Email already registered");
        }

        patient.setPassword(
                passwordEncoder.encode(patient.getPassword())
        );

        Patient savedPatient = patientRepository.save(patient);

        // Do not expose password
        savedPatient.setPassword(null);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(savedPatient);
    }

    // 2. Get All Registered Patients
    @GetMapping
    public ResponseEntity<List<Patient>> getAllPatients() {

        List<Patient> patients = patientRepository.findAll();

        // Hide passwords from API response
        patients.forEach(patient -> patient.setPassword(null));

        return ResponseEntity.ok(patients);
    }

    // 3. Get Patient By ID
    @GetMapping("/{id}")
    public ResponseEntity<?> getPatientById(@PathVariable Long id) {

        return patientRepository.findById(id)
                .map(patient -> {
                    patient.setPassword(null);
                    return ResponseEntity.ok(patient);
                })
                .orElse(ResponseEntity.notFound().build());
    }
}
