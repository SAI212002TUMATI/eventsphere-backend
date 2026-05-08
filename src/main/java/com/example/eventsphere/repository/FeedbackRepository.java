package com.example.eventsphere.repository;

import com.example.eventsphere.entity.Feedback;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface FeedbackRepository extends JpaRepository<Feedback, Long> {
    // Get all reviews for a specific event
    List<Feedback> findByEventId(Long eventId);

    // Get all reviews written by a specific user
    List<Feedback> findByUserId(Long userId);
}