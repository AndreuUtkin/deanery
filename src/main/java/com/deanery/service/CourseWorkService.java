package com.deanery.service;

import com.deanery.entity.CalendarEventType;
import com.deanery.entity.CourseWork;
import io.jmix.core.DataManager;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * Сервис назначения курсовых проектов.
 */
@Service
public class CourseWorkService {

    private final DataManager dataManager;
    private final CalendarService calendarService;

    public CourseWorkService(DataManager dataManager, CalendarService calendarService) {
        this.dataManager = dataManager;
        this.calendarService = calendarService;
    }

    /**
     * Сохраняет курсовой проект. Если задан срок сдачи ({@code dueDate}),
     * автоматически создаётся событие в календаре с дедлайном.
     */
    @Transactional
    public CourseWork assignCourseWork(CourseWork courseWork) {
        CourseWork saved = dataManager.save(courseWork);
        createDeadlineEvent(saved);
        return saved;
    }

    /**
     * Создаёт событие календаря со сроком сдачи курсовой работы.
     */
    public void createDeadlineEvent(CourseWork saved) {
        if (saved.getDueDate() != null) {
            String title = "Сдача курсовой: " + saved.getTopic();
            String description = "Студент: "
                    + (saved.getStudent() != null ? saved.getStudent().getFullName() : "")
                    + (saved.getSupervisor() != null ? "; руководитель: " + saved.getSupervisor() : "");
            LocalDateTime start = saved.getDueDate().atTime(0, 0);
            calendarService.createEvent(title, description, start, start.plusHours(23),
                    CalendarEventType.COURSEWORK_DEADLINE, null, saved.getDiscipline());
        }
    }
}
