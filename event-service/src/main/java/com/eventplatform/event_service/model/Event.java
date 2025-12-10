package com.eventplatform.event_service.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class Event {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;
    private String location;
    private LocalDateTime date;

    private int totalTickets;
    private int availableTickets;
    private double price;

    // 👇 AJOUT EXIGÉ PAR LE PILOTAGE
    private Long organizerId;

    // 👇 Liste simplifiée, stockée en JSON
    @ElementCollection
    private List<Long> participants = new ArrayList<>();
}

