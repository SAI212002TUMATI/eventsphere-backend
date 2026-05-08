package com.example.eventsphere.controller;

import com.example.eventsphere.entity.Event;
import com.example.eventsphere.entity.User;
import com.example.eventsphere.repository.UserRepository;
import com.example.eventsphere.service.EventService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/events")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:3000", allowedHeaders = "*", allowCredentials = "true")
public class EventController {

    private final EventService eventService;
    private final UserRepository userRepository;

    private final String uploadDir = System.getProperty("user.dir") + "/uploads/";

    @GetMapping("/my-bookings")
    public ResponseEntity<?> getMyBookings() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();

        try {
            List<Event> myEvents = eventService.getMyBookings(email);
            return ResponseEntity.ok(myEvents);
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Error fetching your tickets: " + e.getMessage());
        }
    }

    @PostMapping("/{id}/register")
    public ResponseEntity<?> registerForEvent(@PathVariable Long id) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();

        boolean isAdmin = auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));

        if (isAdmin) {
            return ResponseEntity.status(403).body("Admins are not allowed to register for events.");
        }

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found."));

        try {
            eventService.registerUserForEvent(id, user);
            return ResponseEntity.ok("Successfully registered!");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping(value = "/upload", consumes = "multipart/form-data")
    public Event createEvent(
            @RequestParam("title") String title,
            @RequestParam("description") String description,
            @RequestParam("eventDate") String eventDate,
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
        event.setPrice(price);
        event.setMaxCapacity(maxCapacity);
        event.setImageUrl("/uploads/" + fileName);
        event.setCategory(category);

        return eventService.createEvent(event);
    }

    @GetMapping
    public Page<Event> getAllEvents(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {

        return eventService.getAllEvents(page, size, sortBy, sortDir);
    }

    @DeleteMapping("/{id}")
    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> deleteEvent(@PathVariable Long id) {
        try {
            eventService.deleteEvent(id);
            return ResponseEntity.ok(Map.of("message", "Event deleted successfully"));
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Error deleting event: " + e.getMessage());
        }
    }

    private void createUploadFolderIfNotExists() {
        File folder = new File(uploadDir);
        if (!folder.exists()) {
            folder.mkdirs();
        }
    }
}