package com.example.eventsphere.controller;

import com.example.eventsphere.entity.Event; // Import Event
import com.example.eventsphere.entity.Registration;
import com.example.eventsphere.service.RegistrationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/registrations")
@CrossOrigin(origins = "http://localhost:3000")
public class RegistrationController {

    @Autowired
    private RegistrationService registrationService;

    /**
     * Handles the "Book Now" submission.
     */
    @PostMapping("/book/{eventId}/{userId}")
    public ResponseEntity<Registration> bookEvent(
            @PathVariable Long eventId,
            @PathVariable Long userId,
            @RequestBody Registration registrationDetails) {

        Registration savedRegistration = registrationService.registerUserForEvent(eventId, userId, registrationDetails);
        return ResponseEntity.ok(savedRegistration);
    }

    /**
     * UPDATED: Endpoint to fetch all bookings for a specific user.
     * Changed return type to List<Event> to match the Service implementation.
     */
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<Event>> getUserBookings(@PathVariable Long userId) {
        return ResponseEntity.ok(registrationService.getMyBookings(userId));
    }
}