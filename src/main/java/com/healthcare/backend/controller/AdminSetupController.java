
package com.healthcare.backend.controller;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import com.healthcare.backend.model.Admin;
import com.healthcare.backend.repository.AdminRepository;

@RestController
@RequestMapping("/api/admin/setup")
@CrossOrigin(origins = "http://localhost:5173")
public class AdminSetupController {

    private final AdminRepository adminRepository;
    private final PasswordEncoder passwordEncoder;

    public AdminSetupController(
            AdminRepository adminRepository,
            PasswordEncoder passwordEncoder) {

        this.adminRepository = adminRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @PostMapping
    public ResponseEntity<?> createAdmin(
            @RequestBody Map<String, String> data) {

        if (adminRepository.count() > 0) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("Admin account already exists");
        }

        Admin admin = new Admin();

        admin.setName(data.get("name"));
        admin.setEmail(data.get("email"));
        admin.setPassword(
                passwordEncoder.encode(data.get("password"))
        );

        Admin savedAdmin = adminRepository.save(admin);

        return ResponseEntity.status(HttpStatus.CREATED).body(
                Map.of(
                        "id", savedAdmin.getId(),
                        "name", savedAdmin.getName(),
                        "email", savedAdmin.getEmail()
                )
        );
    }
}
