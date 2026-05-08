package com.example.eventsphere.service.impl;

import com.example.eventsphere.entity.Event;
import com.example.eventsphere.entity.User;
import com.example.eventsphere.entity.Registration;
import com.example.eventsphere.repository.EventRepository;
import com.example.eventsphere.repository.UserRepository;
import com.example.eventsphere.repository.RegistrationRepository;
import com.example.eventsphere.service.EventService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class EventServiceImpl implements EventService {

    private final EventRepository eventRepository;
    private final UserRepository userRepository;
    private final RegistrationRepository registrationRepository;

    @Override
    @Transactional
    public Event createEvent(Event event) {
        if (event.getRegisteredCount() == null)
            event.setRegisteredCount(0);
        return eventRepository.save(event);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Event> getAllEvents(int page, int size, String sortBy, String sortDir) {
        Sort sort = sortDir.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();

        Pageable pageable = PageRequest.of(page, size, sort);
        return eventRepository.findAll(pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public Event getEventById(Long id) {
        return eventRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Event not found with id: " + id));
    }

    @Override
    @Transactional
    public Event updateEvent(Long id, Event updatedEvent) {
        Event existingEvent = getEventById(id);

        if (updatedEvent.getMaxCapacity() < existingEvent.getRegisteredCount()) {
            throw new RuntimeException("Max capacity cannot be less than registered count!");
        }

        existingEvent.setTitle(updatedEvent.getTitle());
        existingEvent.setDescription(updatedEvent.getDescription());
        existingEvent.setEventDate(updatedEvent.getEventDate());
        existingEvent.setLocation(updatedEvent.getLocation());
        existingEvent.setPrice(updatedEvent.getPrice());
        existingEvent.setMaxCapacity(updatedEvent.getMaxCapacity());
        existingEvent.setRegisteredCount(updatedEvent.getRegisteredCount());
        existingEvent.setCategory(updatedEvent.getCategory());

        if (updatedEvent.getImageUrl() != null && !updatedEvent.getImageUrl().isEmpty()) {
            existingEvent.setImageUrl(updatedEvent.getImageUrl());
        }

        return eventRepository.save(existingEvent);
    }

    /**
     * FULL UPDATE: DELETE LOGIC
     * Handles the deletion of registrations linked to the event
     * before deleting the event itself.
     */
    @Override
    @Transactional
    public void deleteEvent(Long id) {
        Event event = eventRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Event not found with id: " + id));

        // 1. Manually remove all registrations associated with this event
        // This prevents foreign key constraint violations in the database
        if (event.getRegistrations() != null && !event.getRegistrations().isEmpty()) {
            registrationRepository.deleteAll(event.getRegistrations());
            event.getRegistrations().clear();
        }

        // 2. Delete the event entity
        eventRepository.delete(event);
    }

    @Override
    public String saveImage(MultipartFile file) {
        try {
            String uploadsDir = System.getProperty("user.dir") + "/uploads/";
            File dir = new File(uploadsDir);
            if (!dir.exists())
                dir.mkdirs();

            String fileName = System.currentTimeMillis() + "_" + file.getOriginalFilename();
            file.transferTo(new File(uploadsDir + fileName));

            return "/uploads/" + fileName;
        } catch (Exception e) {
            throw new RuntimeException("Failed to store file: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public Event registerUserForEvent(Long eventId, User user) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new RuntimeException("Event not found."));

        User persistenceUser = userRepository.findByEmail(user.getEmail())
                .orElseThrow(() -> new RuntimeException("User not found. Please login again."));

        if (event.getRegisteredCount() >= event.getMaxCapacity()) {
            throw new RuntimeException("Event is full!");
        }

        // Check if already registered
        boolean alreadyRegistered = persistenceUser.getRegistrations().stream()
                .anyMatch(reg -> reg.getEvent().getId().equals(eventId));

        if (alreadyRegistered) {
            throw new RuntimeException("You are already registered for this event.");
        }

        // Create new Registration entry
        Registration registration = Registration.builder()
                .user(persistenceUser)
                .event(event)
                .attendeeName(persistenceUser.getName())
                .build();

        // Maintain relationships
        persistenceUser.getRegistrations().add(registration);
        event.getRegistrations().add(registration);

        event.setRegisteredCount(event.getRegisteredCount() + 1);

        registrationRepository.save(registration);
        userRepository.save(persistenceUser);
        return eventRepository.saveAndFlush(event);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Event> getEventsByCategory(String category) {
        return eventRepository.findByCategoryIgnoreCase(category);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Event> getMyBookings(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return user.getRegistrations().stream()
                .map(Registration::getEvent)
                .sorted((e1, e2) -> e2.getEventDate().compareTo(e1.getEventDate()))
                .collect(Collectors.toList());
    }
}