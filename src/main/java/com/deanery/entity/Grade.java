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
 * Оценка (результат экзамена) студента по дисциплине.
 */
@JmixEntity
@Table(name = "GRADE")
@Entity
public class Grade extends BaseEntity {

    @JoinColumn(name = "STUDENT_ID", nullable = false)
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private StudentCard student;

    @JoinColumn(name = "DISCIPLINE_ID", nullable = false)
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Discipline discipline;

    /**
     * Оценка в баллах (2–5).
     */
    @Column(name = "SCORE")
    private Integer score;

    @Column(name = "GRADE_DATE")
    private LocalDate gradeDate;

    public StudentCard getStudent() {
        return student;
    }

    public void setStudent(StudentCard student) {
        this.student = student;
    }

    public Discipline getDiscipline() {
        return discipline;
    }

    public void setDiscipline(Discipline discipline) {
        this.discipline = discipline;
    }

    public Integer getScore() {
        return score;
    }

    public void setScore(Integer score) {
        this.score = score;
    }

    public LocalDate getGradeDate() {
        return gradeDate;
    }

    public void setGradeDate(LocalDate gradeDate) {
        this.gradeDate = gradeDate;
    }

    @InstanceName
    @DependsOnProperties({"student", "discipline", "score"})
    public String getInstanceName() {
        String s = student != null ? student.getFullName() : "";
        String d = discipline != null ? discipline.getName() : "";
        return s + " — " + d + (score != null ? " (" + score + ")" : "");
    }
}
