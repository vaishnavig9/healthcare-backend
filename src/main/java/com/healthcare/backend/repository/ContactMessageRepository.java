package com.healthcare.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.healthcare.backend.model.ContactMessage;

public interface ContactMessageRepository
        extends JpaRepository<ContactMessage, Long> {

}