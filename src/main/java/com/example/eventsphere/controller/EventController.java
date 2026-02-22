package com.example.eventsphere.controller;

import com.example.eventsphere.entity.Event;
import com.example.eventsphere.service.EventService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.data.domain.Page;

import java.io.File;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/events")
@CrossOrigin(origins = "*")
public class EventController {

    @Autowired
    private EventService eventService;

    private final String uploadDir = System.getProperty("user.dir") + "/uploads/";

    @PostMapping(value = "/upload", consumes = "multipart/form-data")
    public Event createEvent(
            @RequestParam("title") String title,
            @RequestParam("description") String description,
            @RequestParam("eventDate") String eventDate,
            @RequestParam("location") String location,
            @RequestParam("price") Double price,
            @RequestParam("maxCapacity") Integer maxCapacity,
            @RequestParam("category") String category,
            @RequestParam("image") MultipartFile image) {

        createUploadFolderIfNotExists();

        String fileName = System.currentTimeMillis() + "_" + image.getOriginalFilename();

        try {
            image.transferTo(new File(uploadDir + fileName));
        } catch (Exception e) {
            throw new RuntimeException("Image upload failed: " + e.getMessage());
        }

        Event event = new Event();
        event.setTitle(title);
        event.setDescription(description);
        event.setEventDate(LocalDateTime.parse(eventDate));
        event.setLocation(location);
        event.setPrice(price);
        event.setMaxCapacity(maxCapacity);
        event.setImageUrl("/uploads/" + fileName);
        event.setCategory(category);

        return eventService.createEvent(event);
    }

    @GetMapping
    public Page<Event> getAllEvents(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir) {

        return eventService.getAllEvents(page, size, sortBy, sortDir);
    }

    @GetMapping("/{id}")
    public Event getEventById(@PathVariable Long id) {
        return eventService.getEventById(id);
    }

    @GetMapping("/category/{category}")
    public List<Event> getEventsByCategory(@PathVariable String category) {
        return eventService.getEventsByCategory(category);
    }

    @PutMapping(value = "/{id}", consumes = "multipart/form-data")
    public Event updateEvent(
            @PathVariable Long id,
            @RequestParam("title") String title,
            @RequestParam("description") String description,
            @RequestParam("eventDate") String eventDate,
            @RequestParam("location") String location,
            @RequestParam("price") Double price,
            @RequestParam("maxCapacity") Integer maxCapacity,
            @RequestParam("category") String category,
            @RequestParam(value = "image", required = false) MultipartFile image) {

        Event existingEvent = eventService.getEventById(id);

        createUploadFolderIfNotExists();

        if (image != null && !image.isEmpty()) {

            if (existingEvent.getImageUrl() != null) {
                File oldFile = new File(System.getProperty("user.dir") + existingEvent.getImageUrl());
                if (oldFile.exists()) {
                    oldFile.delete();
                }
            }

            String fileName = System.currentTimeMillis() + "_" + image.getOriginalFilename();

            try {
                image.transferTo(new File(uploadDir + fileName));
            } catch (Exception e) {
                throw new RuntimeException("Image upload failed: " + e.getMessage());
            }

            existingEvent.setImageUrl("/uploads/" + fileName);
        }

        existingEvent.setTitle(title);
        existingEvent.setDescription(description);
        existingEvent.setEventDate(LocalDateTime.parse(eventDate));
        existingEvent.setLocation(location);
        existingEvent.setPrice(price);
        existingEvent.setMaxCapacity(maxCapacity);
        existingEvent.setCategory(category);

        return eventService.createEvent(existingEvent);
    }

    @DeleteMapping("/{id}")
    public String deleteEvent(@PathVariable Long id) {

        Event event = eventService.getEventById(id);

        if (event.getImageUrl() != null) {
            File file = new File(System.getProperty("user.dir") + event.getImageUrl());
            if (file.exists()) {
                file.delete();
            }
        }

        eventService.deleteEvent(id);

        return "Event deleted successfully!";
    }

    private void createUploadFolderIfNotExists() {
        File folder = new File(uploadDir);
        if (!folder.exists()) {
            folder.mkdirs();
        }
    }

    @PostMapping("/{eventId}/register/{userId}")
    public Event registerForEvent(@PathVariable Long eventId, @PathVariable Long userId) {
        return eventService.registerForEvent(eventId, userId);
    }
}