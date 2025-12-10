package com.eventplatform.event_service.service;

import com.eventplatform.event_service.dto.EventRequest;
import com.eventplatform.event_service.model.Event;
import com.eventplatform.event_service.repository.EventRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class EventServiceImpl implements EventService {

    private final EventRepository eventRepository;

    @Override
    public Event create(EventRequest req) {

        Event event = Event.builder()
                .title(req.getTitle())
                .location(req.getLocation())
                .date(LocalDateTime.parse(req.getDate()))
                .totalTickets(req.getTotalTickets())
                .availableTickets(req.getTotalTickets())
                .price(req.getPrice())
                .organizerId(req.getOrganizerId())
                .participants(new ArrayList<>())
                .build();

        return eventRepository.save(event);
    }


    @Override
    public List<Event> getAll() {
        return eventRepository.findAll();
    }

    @Override
    public Event getById(Long id) {
        return eventRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Event not found"));
    }
    @Override
    public Event update(Long id, EventRequest request) {
        Event event = getById(id);

        event.setTitle(request.getTitle());
        event.setLocation(request.getLocation());
        event.setDate(LocalDateTime.parse(request.getDate()));
        event.setTotalTickets(request.getTotalTickets());

        // ⚠️ Reset availableTickets selon totalTickets
        event.setAvailableTickets(request.getTotalTickets());

        event.setPrice(request.getPrice());

        return eventRepository.save(event);
    }

    @Override
    public void delete(Long id) {
        if (!eventRepository.existsById(id))
            throw new RuntimeException("Event not found");

        eventRepository.deleteById(id);
    }
}
