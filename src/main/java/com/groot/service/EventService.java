package com.groot.service;

import com.groot.model.Event;
import com.groot.model.EventType;
import com.groot.repository.EventRepository;
import com.groot.repository.EventTypeRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * 事件服务
 */
@Service
@Transactional
public class EventService {

    private static final Logger logger = LoggerFactory.getLogger(EventService.class);

    @Autowired
    private EventRepository eventRepository;

    @Autowired
    private EventTypeRepository eventTypeRepository;

    /**
     * 获取所有活跃的事件类型
     */
    public List<EventType> getActiveEventTypes() {
        return eventTypeRepository.findByIsActiveTrue();
    }

    /**
     * 根据服务名称、事件类型和时间范围获取事件
     */
    public List<Event> getEventsByServiceAndTypeAndTimeRange(String serviceName, String eventTypeName, 
                                                           LocalDateTime startTime, LocalDateTime endTime) {
        return eventRepository.findByServiceNameAndEventTypeNameAndTimeRange(
            serviceName, eventTypeName, startTime, endTime);
    }

    /**
     * 根据服务名称和时间范围获取事件
     */
    public List<Event> getEventsByServiceAndTimeRange(String serviceName, 
                                                     LocalDateTime startTime, LocalDateTime endTime) {
        return eventRepository.findByServiceNameAndTimeRange(serviceName, startTime, endTime);
    }

    /**
     * 根据时间范围获取事件
     */
    public List<Event> getEventsByTimeRange(LocalDateTime startTime, LocalDateTime endTime) {
        return eventRepository.findByStartTimeBetween(startTime, endTime);
    }

    /**
     * 保存事件
     */
    public Event saveEvent(Event event) {
        return eventRepository.save(event);
    }

    /**
     * 批量保存事件
     */
    public List<Event> saveEvents(List<Event> events) {
        return eventRepository.saveAll(events);
    }

    /**
     * 根据ID获取事件
     */
    public Optional<Event> getEventById(Long id) {
        return eventRepository.findById(id);
    }

    /**
     * 删除事件
     */
    public void deleteEvent(Long id) {
        eventRepository.deleteById(id);
    }

    /**
     * 根据严重程度获取事件
     */
    public List<Event> getEventsBySeverity(Event.EventSeverity severity) {
        return eventRepository.findBySeverity(severity);
    }

    /**
     * 获取最近的事件
     */
    public List<Event> getRecentEvents(int limit) {
        Pageable pageable = PageRequest.of(0, limit);
        return eventRepository.findRecentEvents(pageable);
    }
}