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
 * Оценка студента по дисциплине (запись ведомости).
 */
@JmixEntity
@Table(name = "GRADE")
@Entity
public class Grade extends BaseEntity {

    @OnDelete(DeletePolicy.CASCADE)
    @JoinColumn(name = "STUDENT_ID", nullable = false)
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Student student;

    @JoinColumn(name = "DISCIPLINE_ID", nullable = false)
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Discipline discipline;

    @Column(name = "SEMESTER")
    private Integer semester;

    @Column(name = "CONTROL_TYPE", length = 50)
    private String controlType;

    /**
     * Оценка по пятибалльной шкале: 2, 3, 4, 5. Для незачёта/неудовлетворительно — 2.
     */
    @Column(name = "VALUE_")
    private Integer value;

    @Column(name = "GRADE_DATE")
    private LocalDate gradeDate;

    @Column(name = "TEACHER", length = 255)
    private String teacher;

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

    public ControlType getControlType() {
        return controlType == null ? null : ControlType.fromId(controlType);
    }

    public void setControlType(ControlType controlType) {
        this.controlType = controlType == null ? null : controlType.getId();
    }

    public Integer getValue() {
        return value;
    }

    public void setValue(Integer value) {
        this.value = value;
    }

    public LocalDate getGradeDate() {
        return gradeDate;
    }

    public void setGradeDate(LocalDate gradeDate) {
        this.gradeDate = gradeDate;
    }

    public String getTeacher() {
        return teacher;
    }

    public void setTeacher(String teacher) {
        this.teacher = teacher;
    }

    @InstanceName
    @DependsOnProperties({"student", "discipline", "value"})
    public String getInstanceName() {
        String studentName = student != null ? student.getFullName() : "";
        String disciplineName = discipline != null ? discipline.getName() : "";
        return studentName + " — " + disciplineName + (value != null ? " (" + value + ")" : "");
    }
}
