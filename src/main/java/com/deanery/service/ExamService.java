package com.deanery.service;

import com.deanery.entity.CalendarEvent;
import com.deanery.entity.CalendarEventType;
import com.deanery.entity.Exam;
import io.jmix.core.DataManager;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * Сервис назначения экзаменов. При сохранении экзамена автоматически
 * создаётся (или обновляется) соответствующее событие в календаре.
 */
@Service
public class ExamService {

    private final DataManager dataManager;
    private final CalendarService calendarService;

    public ExamService(DataManager dataManager, CalendarService calendarService) {
        this.dataManager = dataManager;
        this.calendarService = calendarService;
    }

    /**
     * Сохраняет экзамен и синхронизирует событие календаря.
     */
    @Transactional
    public Exam scheduleExam(Exam exam) {
        Exam saved = dataManager.save(exam);
        syncCalendarEvent(saved);
        return dataManager.save(saved);
    }

    /**
     * Синхронизирует событие календаря для экзамена (создаёт или обновляет).
     * Можно вызывать перед сохранением сущности — сама сущность экзамена не сохраняется.
     */
    public void syncCalendarEvent(Exam exam) {
        if (exam.getExamDateTime() == null) {
            return;
        }
        String title = buildTitle(exam);
        String description = buildDescription(exam);
        LocalDateTime start = exam.getExamDateTime();
        LocalDateTime end = start.plusHours(1).plusMinutes(30);

        CalendarEvent event = exam.getCalendarEvent();
        if (event == null) {
            event = calendarService.createEvent(title, description, start, end,
                    CalendarEventType.EXAM, exam.getGroup(), exam.getDiscipline());
            exam.setCalendarEvent(event);
        } else {
            calendarService.updateEvent(event, title, description, start, end);
        }
    }

    private String buildTitle(Exam exam) {
        String discipline = exam.getDiscipline() != null ? exam.getDiscipline().getName() : "";
        String group = exam.getGroup() != null ? exam.getGroup().getName() : "";
        return "Экзамен: " + discipline + " (" + group + ")";
    }

    private String buildDescription(Exam exam) {
        StringBuilder sb = new StringBuilder();
        if (exam.getRoom() != null) {
            sb.append("Аудитория: ").append(exam.getRoom());
        }
        if (exam.getExaminer() != null) {
            if (sb.length() > 0) {
                sb.append("; ");
            }
            sb.append("Экзаменатор: ").append(exam.getExaminer());
        }
        return sb.toString();
    }
}
