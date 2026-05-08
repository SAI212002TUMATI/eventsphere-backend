package com.example.eventsphere.service;

import com.example.eventsphere.entity.Event;
import com.example.eventsphere.entity.User;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.data.domain.Page;
import java.util.List;

public interface EventService {

    Event createEvent(Event event);

    Page<Event> getAllEvents(int page, int size, String sortBy, String sortDir);

    Event getEventById(Long id);

    Event updateEvent(Long id, Event event);

    void deleteEvent(Long id);

    String saveImage(MultipartFile file);

    // UPDATED: Now accepts the User object to handle the many-to-many relationship
    Event registerUserForEvent(Long eventId, User user);

    List<Event> getEventsByCategory(String category);

    List<Event> getMyBookings(String email);
}