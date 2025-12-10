package com.eventplatform.event_service.dto;

import lombok.Data;

@Data
public class EventRequest {
    private String title;
    private String location;
    private String date; // ISO string
    private int totalTickets;
    private double price;
    private Long organizerId;
}
