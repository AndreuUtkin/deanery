package com.deanery.entity;

import io.jmix.core.DeletePolicy;
import io.jmix.core.entity.annotation.OnDelete;
import io.jmix.core.metamodel.annotation.DependsOnProperties;
import io.jmix.core.metamodel.annotation.InstanceName;
import io.jmix.core.metamodel.annotation.JmixEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Расписание экзаменов. При выставлении даты экзамена автоматически создаётся
 * событие в календаре (см. сервис {@code ExamScheduleService}).
 */
@JmixEntity
@Table(name = "EXAM_SCHEDULE")
@Entity
public class ExamSchedule extends BaseEntity {

    @JoinColumn(name = "DISCIPLINE_ID")
    @ManyToOne(fetch = FetchType.LAZY)
    private Discipline discipline;

    @JoinColumn(name = "GROUP_ID")
    @ManyToOne(fetch = FetchType.LAZY)
    private AcademicGroup group;

    @Column(name = "EXAM_DATE")
    private LocalDate examDate;

    @Column(name = "EXAM_TIME")
    private LocalTime examTime;

    @Column(name = "ROOM", length = 100)
    private String room;

    @Column(name = "TEACHER", length = 255)
    private String teacher;

    @JoinColumn(name = "CALENDAR_EVENT_ID")
    @ManyToOne(fetch = FetchType.LAZY)
    private CalendarEvent calendarEvent;

    public Discipline getDiscipline() {
        return discipline;
    }

    public void setDiscipline(Discipline discipline) {
        this.discipline = discipline;
    }

    public AcademicGroup getGroup() {
        return group;
    }

    public void setGroup(AcademicGroup group) {
        this.group = group;
    }

    public LocalDate getExamDate() {
        return examDate;
    }

    public void setExamDate(LocalDate examDate) {
        this.examDate = examDate;
    }

    public LocalTime getExamTime() {
        return examTime;
    }

    public void setExamTime(LocalTime examTime) {
        this.examTime = examTime;
    }

    public String getRoom() {
        return room;
    }

    public void setRoom(String room) {
        this.room = room;
    }

    public String getTeacher() {
        return teacher;
    }

    public void setTeacher(String teacher) {
        this.teacher = teacher;
    }

    public CalendarEvent getCalendarEvent() {
        return calendarEvent;
    }

    public void setCalendarEvent(CalendarEvent calendarEvent) {
        this.calendarEvent = calendarEvent;
    }

    @InstanceName
    @DependsOnProperties({"discipline", "group", "examDate"})
    public String getInstanceName() {
        String d = discipline != null ? discipline.getName() : "";
        String g = group != null ? group.getName() : "";
        return d + " — " + g + (examDate != null ? " (" + examDate + ")" : "");
    }
}
