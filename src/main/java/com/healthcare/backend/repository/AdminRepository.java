
package com.healthcare.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.healthcare.backend.model.Admin;

public interface AdminRepository extends JpaRepository<Admin, Long> {

    Admin findByEmail(String email);

    boolean existsByEmail(String email);
}
