package com.deanery.service;

import com.deanery.entity.CalendarEvent;
import com.deanery.entity.CalendarEventType;
import com.deanery.entity.Discipline;
import com.deanery.entity.StudentGroup;
import io.jmix.core.DataManager;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Сервис работы с событиями календаря деканата.
 */
@Service
public class CalendarService {

    private final DataManager dataManager;

    public CalendarService(DataManager dataManager) {
        this.dataManager = dataManager;
    }

    @Transactional
    public CalendarEvent createEvent(String title,
                                     String description,
                                     LocalDateTime start,
                                     LocalDateTime end,
                                     CalendarEventType type,
                                     StudentGroup group,
                                     Discipline discipline) {
        CalendarEvent event = dataManager.create(CalendarEvent.class);
        event.setTitle(title);
        event.setDescription(description);
        event.setStartDateTime(start);
        event.setEndDateTime(end);
        event.setEventType(type);
        event.setGroup(group);
        event.setDiscipline(discipline);
        event.setAllDay(false);
        return dataManager.save(event);
    }

    @Transactional
    public CalendarEvent updateEvent(CalendarEvent event,
                                     String title,
                                     String description,
                                     LocalDateTime start,
                                     LocalDateTime end) {
        event.setTitle(title);
        event.setDescription(description);
        event.setStartDateTime(start);
        event.setEndDateTime(end);
        return dataManager.save(event);
    }

    public List<CalendarEvent> findEvents(LocalDate from, LocalDate to) {
        return dataManager.load(CalendarEvent.class)
                .query("select e from CalendarEvent e " +
                        "where e.startDateTime >= :from and e.startDateTime < :to " +
                        "order by e.startDateTime")
                .parameter("from", from.atStartOfDay())
                .parameter("to", to.plusDays(1).atStartOfDay())
                .list();
    }

    public List<CalendarEvent> findAllEvents() {
        return dataManager.load(CalendarEvent.class)
                .query("select e from CalendarEvent e order by e.startDateTime")
                .list();
    }
}
