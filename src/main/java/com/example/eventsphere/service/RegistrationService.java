package com.example.eventsphere.service;

import com.example.eventsphere.entity.Event;
import com.example.eventsphere.entity.Registration;
import com.example.eventsphere.entity.User;
import com.example.eventsphere.repository.EventRepository;
import com.example.eventsphere.repository.RegistrationRepository;
import com.example.eventsphere.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class RegistrationService {

    @Autowired
    private RegistrationRepository registrationRepository;

    @Autowired
    private EventRepository eventRepository;

    @Autowired
    private UserRepository userRepository;

    /**
     * Handles the "Book Now" logic.
     * It saves the attendee details and links them to the correct User and Event.
     */
    @Transactional
    public Registration registerUserForEvent(Long eventId, Long userId, Registration registrationData) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new RuntimeException("Error: Event not found."));

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Error: User not found."));

        // --- CAPACITY CHECK ---
        if (event.getRegisteredCount() >= event.getMaxCapacity()) {
            throw new RuntimeException("Error: This event is already fully booked.");
        }

        registrationData.setEvent(event);
        registrationData.setUser(user);

        // --- INCREMENT COUNT ---
        event.setRegisteredCount(event.getRegisteredCount() + 1);
        eventRepository.save(event); // Updates the 'events' table

        return registrationRepository.save(registrationData);
    }

    /**
     * FIX FOR COMPILATION ERROR:
     * Added getMyBookings(Long userId) to resolve the "cannot find symbol" error
     * in RegistrationController.
     */
    @Transactional(readOnly = true)
    public List<Event> getMyBookings(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found with ID: " + userId));

        // Extracts the Event objects from the user's list of registrations
        return user.getRegistrations().stream()
                .map(Registration::getEvent)
                .collect(Collectors.toList());
    }
}