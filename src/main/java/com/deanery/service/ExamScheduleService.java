package com.deanery.service;

import com.deanery.entity.CalendarEvent;
import com.deanery.entity.CalendarEventType;
import com.deanery.entity.ExamSchedule;
import io.jmix.core.DataManager;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * Сервис расписания экзаменов. При выставлении даты экзамена автоматически
 * создаётся (или обновляется) событие в календаре расписания.
 */
@Service
public class ExamScheduleService {

    private final DataManager dataManager;
    private final CalendarService calendarService;

    public ExamScheduleService(DataManager dataManager, CalendarService calendarService) {
        this.dataManager = dataManager;
        this.calendarService = calendarService;
    }

    @Transactional
    public ExamSchedule scheduleExam(ExamSchedule exam) {
        ExamSchedule saved = dataManager.save(exam);
        syncCalendarEvent(saved);
        return dataManager.save(saved);
    }

    /**
     * Создаёт/обновляет событие календаря для экзамена. Можно вызывать перед
     * сохранением сущности — сама сущность экзамена не сохраняется.
     */
    public void syncCalendarEvent(ExamSchedule exam) {
        if (exam.getExamDate() == null) {
            return;
        }
        LocalTime time = exam.getExamTime() != null ? exam.getExamTime() : LocalTime.of(9, 0);
        LocalDateTime start = LocalDateTime.of(exam.getExamDate(), time);
        LocalDateTime end = start.plusHours(1).plusMinutes(30);

        String title = "Экзамен: "
                + (exam.getDiscipline() != null ? exam.getDiscipline().getName() : "")
                + " (" + (exam.getGroup() != null ? exam.getGroup().getName() : "") + ")";
        StringBuilder desc = new StringBuilder();
        if (exam.getRoom() != null) {
            desc.append("Аудитория: ").append(exam.getRoom());
        }
        if (exam.getTeacher() != null) {
            if (desc.length() > 0) desc.append("; ");
            desc.append("Преподаватель: ").append(exam.getTeacher());
        }

        CalendarEvent event = exam.getCalendarEvent();
        if (event == null) {
            event = calendarService.createEvent(title, desc.toString(), start, end,
                    CalendarEventType.EXAM, exam.getGroup(), exam.getDiscipline());
            exam.setCalendarEvent(event);
        } else {
            calendarService.updateEvent(event, title, desc.toString(), start, end);
        }
    }
}
