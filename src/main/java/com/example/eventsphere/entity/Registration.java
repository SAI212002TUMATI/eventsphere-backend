package com.example.eventsphere.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "event_registrations")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
// FIX: Critical for handling the LAZY loading proxies for User and Event
@JsonIgnoreProperties({ "hibernateLazyInitializer", "handler" })
public class Registration {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    // Avoid circular reference if User also lists registrations
    @JsonIgnoreProperties("registrations")
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "event_id", nullable = false)
    // Avoid circular reference back to event
    @JsonIgnoreProperties("registrations")
    private Event event;

    private String attendeeName;
    private String contactNo;
    private String userLocation;

    @Column(columnDefinition = "TEXT")
    private String feedback;

    private Integer rating;

    private LocalDateTime registeredAt;

    @PrePersist
    protected void onRegister() {
        this.registeredAt = LocalDateTime.now();
    }
}