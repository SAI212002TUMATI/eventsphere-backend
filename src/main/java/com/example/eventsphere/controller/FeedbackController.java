package com.example.eventsphere.controller;

import com.example.eventsphere.entity.Feedback;
import com.example.eventsphere.repository.FeedbackRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/feedback")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:3000")
public class FeedbackController {

    private final FeedbackRepository feedbackRepository;

    // Users use this to submit
    @PostMapping("/add")
    public ResponseEntity<?> submitFeedback(@RequestBody Feedback feedback) {
        return ResponseEntity.ok(feedbackRepository.save(feedback));
    }

    // Event details page uses this
    @GetMapping("/event/{eventId}")
    public ResponseEntity<List<Feedback>> getEventFeedback(@PathVariable Long eventId) {
        return ResponseEntity.ok(feedbackRepository.findByEventId(eventId));
    }

    /**
     * NEW: Admin Review History
     * Fetches all feedback from all users for all events
     */
    @GetMapping("/all")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<Feedback>> getAllFeedback() {
        // You might want to add a findByOrderByIdDesc() in your Repository
        return ResponseEntity.ok(feedbackRepository.findAll());
    }
}