package com.example.eventsphere.service.impl;

import com.example.eventsphere.entity.Event;
import com.example.eventsphere.repository.EventRepository;
import com.example.eventsphere.service.EventService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import java.io.File;
import java.util.ArrayList;
import java.util.List;

@Service
public class EventServiceImpl implements EventService {

    @Autowired
    private EventRepository eventRepository;

    @Override
    public Event createEvent(Event event) {
        event.setRegisteredCount(0);
        return eventRepository.save(event);
    }

    @Override
    public Page<Event> getAllEvents(int page, int size, String sortBy, String sortDir) {

        Sort sort = sortDir.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();

        Pageable pageable = PageRequest.of(page, size, sort);

        return eventRepository.findAll(pageable);
    }

    @Override
    public Event getEventById(Long id) {
        return eventRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Event not found with id: " + id));
    }

    @Override
    public Event updateEvent(Long id, Event updatedEvent) {
        Event existingEvent = getEventById(id);

        // Capacity validation
        if (updatedEvent.getMaxCapacity() < existingEvent.getRegisteredCount()) {
            throw new RuntimeException("Max capacity cannot be less than registered count!");
        }

        existingEvent.setTitle(updatedEvent.getTitle());
        existingEvent.setDescription(updatedEvent.getDescription());
        existingEvent.setEventDate(updatedEvent.getEventDate());
        existingEvent.setLocation(updatedEvent.getLocation());
        existingEvent.setPrice(updatedEvent.getPrice());
        existingEvent.setMaxCapacity(updatedEvent.getMaxCapacity());

        // Only update registeredCount if needed
        existingEvent.setRegisteredCount(updatedEvent.getRegisteredCount());

        // Update imageUrl if present
        if (updatedEvent.getImageUrl() != null && !updatedEvent.getImageUrl().isEmpty()) {
            existingEvent.setImageUrl(updatedEvent.getImageUrl());
        }

        return eventRepository.save(existingEvent);
    }

    @Override
    public void deleteEvent(Long id) {
        Event event = getEventById(id);
        eventRepository.delete(event);
    }

    @Override
    public String saveImage(MultipartFile file) {
        try {
            // Folder path
            String uploadsDir = System.getProperty("user.dir") + "/uploads/";
            File dir = new File(uploadsDir);
            if (!dir.exists()) {
                dir.mkdirs();
            }

            // Unique filename
            String originalFilename = file.getOriginalFilename();
            String fileName = System.currentTimeMillis() + "_" + originalFilename;
            String filePath = uploadsDir + fileName;

            // Save file
            file.transferTo(new File(filePath));

            // Return path for DB
            return "/uploads/" + fileName;

        } catch (Exception e) {
            throw new RuntimeException("Failed to store file: " + e.getMessage());
        }
    }

    @Override
    public Event registerForEvent(Long eventId, Long userId) {
        Event event = getEventById(eventId);

        // Initialize registered count if null
        if (event.getRegisteredCount() == null) {
            event.setRegisteredCount(0);
        }

        // Initialize max capacity
        if (event.getMaxCapacity() == null) {
            throw new RuntimeException("Max capacity is not set for this event.");
        }

        // Check if event is full
        if (event.getRegisteredCount() >= event.getMaxCapacity()) {
            throw new RuntimeException("Event is full! No more registrations allowed.");
        }

        // Initialize registered user list if null
        if (event.getRegisteredUserIds() == null) {
            event.setRegisteredUserIds(new ArrayList<>());
        }

        // For testing: always increase count by 1
        event.setRegisteredCount(event.getRegisteredCount() + 1);

        // Optionally, add the userId to list (just for tracking, duplicates allowed)
        event.getRegisteredUserIds().add(userId);

        return eventRepository.save(event);
    }

    @Override
    public List<Event> getEventsByCategory(String category) {
        return eventRepository.findByCategoryIgnoreCase(category);
    }
}