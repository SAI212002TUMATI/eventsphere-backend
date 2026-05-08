package com.example.eventsphere.repository;

import com.example.eventsphere.entity.Registration;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RegistrationRepository extends JpaRepository<Registration, Long> {

    /**
     * Finds all registrations for a specific user.
     * JOIN FETCH is used to load User and Event data in a single SQL query,
     * preventing the N+1 select problem in your console.
     */
    @Query("SELECT r FROM Registration r JOIN FETCH r.event JOIN FETCH r.user WHERE r.user.id = :userId")
    List<Registration> findByUserId(@Param("userId") Long userId);

    /**
     * Finds all registrations for a specific event.
     * Useful for Admin dashboards to see who has signed up for an event.
     */
    @Query("SELECT r FROM Registration r JOIN FETCH r.user WHERE r.event.id = :eventId")
    List<Registration> findByEventId(@Param("eventId") Long eventId);
}