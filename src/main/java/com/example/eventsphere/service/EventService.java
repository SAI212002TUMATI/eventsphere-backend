package com.example.eventsphere.service;

import com.example.eventsphere.entity.Event;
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

    Event registerForEvent(Long eventId, Long userId);

    List<Event> getEventsByCategory(String category);

}