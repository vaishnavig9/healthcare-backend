package com.healthcare.backend.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.healthcare.backend.model.ContactMessage;
import com.healthcare.backend.repository.ContactMessageRepository;

@RestController
@RequestMapping("/api/contact/messages")
@CrossOrigin(origins = "http://localhost:5173")
public class ContactController {

    private final ContactMessageRepository contactMessageRepository;

    public ContactController(
            ContactMessageRepository contactMessageRepository) {
        this.contactMessageRepository = contactMessageRepository;
    }

    // Save Contact Message
    @PostMapping
    public ResponseEntity<String> saveMessage(
            @RequestBody ContactMessage contactMessage) {

        contactMessageRepository.save(contactMessage);

        return ResponseEntity.ok(
                "Message submitted successfully.");
    }

    // Get All Contact Messages (Admin)
    @GetMapping
    public ResponseEntity<List<ContactMessage>> getAllMessages() {

        return ResponseEntity.ok(
                contactMessageRepository.findAll());
    }
    
 // Delete Contact Message (Admin)
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteMessage(@PathVariable Long id) {

        if (!contactMessageRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        contactMessageRepository.deleteById(id);

        return ResponseEntity.ok(
                "Contact message deleted successfully.");
    }
}