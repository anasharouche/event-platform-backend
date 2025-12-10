package com.eventplatform.event_service.service;

import com.eventplatform.event_service.model.Event;
import com.eventplatform.event_service.dto.EventRequest;

import java.util.List;

public interface EventService {
    Event create(EventRequest request);
    List<Event> getAll();
    Event getById(Long id);
    Event update(Long id, EventRequest request);
    void delete(Long id);
}

