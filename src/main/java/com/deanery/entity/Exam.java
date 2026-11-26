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

import java.time.LocalDateTime;

/**
 * Назначенный экзамен (или иная аттестация) у группы по дисциплине.
 * При создании/изменении экзамена сервис автоматически создаёт событие в календаре.
 */
@JmixEntity
@Table(name = "EXAM")
@Entity
public class Exam extends BaseEntity {

    @OnDelete(DeletePolicy.CASCADE)
    @JoinColumn(name = "DISCIPLINE_ID", nullable = false)
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Discipline discipline;

    @JoinColumn(name = "GROUP_ID", nullable = false)
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private StudentGroup group;

    @Column(name = "EXAM_DATE_TIME", nullable = false)
    private LocalDateTime examDateTime;

    @Column(name = "ROOM", length = 100)
    private String room;

    @Column(name = "EXAMINER", length = 255)
    private String examiner;

    @Column(name = "CONTROL_TYPE", length = 50)
    private String controlType = ControlType.EXAM.getId();

    /**
     * Ссылка на автоматически созданное событие календаря.
     */
    @JoinColumn(name = "CALENDAR_EVENT_ID")
    @ManyToOne(fetch = FetchType.LAZY)
    private CalendarEvent calendarEvent;

    public Discipline getDiscipline() {
        return discipline;
    }

    public void setDiscipline(Discipline discipline) {
        this.discipline = discipline;
    }

    public StudentGroup getGroup() {
        return group;
    }

    public void setGroup(StudentGroup group) {
        this.group = group;
    }

    public LocalDateTime getExamDateTime() {
        return examDateTime;
    }

    public void setExamDateTime(LocalDateTime examDateTime) {
        this.examDateTime = examDateTime;
    }

    public String getRoom() {
        return room;
    }

    public void setRoom(String room) {
        this.room = room;
    }

    public String getExaminer() {
        return examiner;
    }

    public void setExaminer(String examiner) {
        this.examiner = examiner;
    }

    public ControlType getControlType() {
        return controlType == null ? null : ControlType.fromId(controlType);
    }

    public void setControlType(ControlType controlType) {
        this.controlType = controlType == null ? null : controlType.getId();
    }

    public CalendarEvent getCalendarEvent() {
        return calendarEvent;
    }

    public void setCalendarEvent(CalendarEvent calendarEvent) {
        this.calendarEvent = calendarEvent;
    }

    @InstanceName
    @DependsOnProperties({"discipline", "group", "examDateTime"})
    public String getInstanceName() {
        String disciplineName = discipline != null ? discipline.getName() : "";
        String groupName = group != null ? group.getName() : "";
        return disciplineName + " — " + groupName
                + (examDateTime != null ? " (" + examDateTime + ")" : "");
    }
}
