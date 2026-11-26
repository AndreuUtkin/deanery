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

/**
 * Курсовой проект (курсовая работа) студента.
 */
@JmixEntity
@Table(name = "COURSE_WORK")
@Entity
public class CourseWork extends BaseEntity {

    @OnDelete(DeletePolicy.CASCADE)
    @JoinColumn(name = "STUDENT_ID", nullable = false)
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Student student;

    @JoinColumn(name = "DISCIPLINE_ID", nullable = false)
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Discipline discipline;

    @Column(name = "SEMESTER")
    private Integer semester;

    @Column(name = "TOPIC", nullable = false, length = 500)
    private String topic;

    @Column(name = "SUPERVISOR", length = 255)
    private String supervisor;

    @Column(name = "ISSUE_DATE")
    private LocalDate issueDate;

    @Column(name = "DUE_DATE")
    private LocalDate dueDate;

    @Column(name = "STATUS", length = 50)
    private String status = CourseWorkStatus.ASSIGNED.getId();

    /**
     * Оценка за защиту (2..5), если проект защищён.
     */
    @Column(name = "GRADE")
    private Integer grade;

    public Student getStudent() {
        return student;
    }

    public void setStudent(Student student) {
        this.student = student;
    }

    public Discipline getDiscipline() {
        return discipline;
    }

    public void setDiscipline(Discipline discipline) {
        this.discipline = discipline;
    }

    public Integer getSemester() {
        return semester;
    }

    public void setSemester(Integer semester) {
        this.semester = semester;
    }

    public String getTopic() {
        return topic;
    }

    public void setTopic(String topic) {
        this.topic = topic;
    }

    public String getSupervisor() {
        return supervisor;
    }

    public void setSupervisor(String supervisor) {
        this.supervisor = supervisor;
    }

    public LocalDate getIssueDate() {
        return issueDate;
    }

    public void setIssueDate(LocalDate issueDate) {
        this.issueDate = issueDate;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }

    public CourseWorkStatus getStatus() {
        return status == null ? null : CourseWorkStatus.fromId(status);
    }

    public void setStatus(CourseWorkStatus status) {
        this.status = status == null ? null : status.getId();
    }

    public Integer getGrade() {
        return grade;
    }

    public void setGrade(Integer grade) {
        this.grade = grade;
    }

    @InstanceName
    @DependsOnProperties({"student", "discipline"})
    public String getInstanceName() {
        String studentName = student != null ? student.getFullName() : "";
        String disciplineName = discipline != null ? discipline.getName() : "";
        return (topic != null ? topic + " " : "") + "(" + studentName + ", " + disciplineName + ")";
    }
}
