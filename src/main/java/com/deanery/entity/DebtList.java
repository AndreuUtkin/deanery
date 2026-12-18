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
 * Список должников — автоматически формируемая запись для студентов,
 * имеющих оценки ниже 3 баллов.
 */
@JmixEntity
@Table(name = "DEBT_LIST")
@Entity
public class DebtList extends BaseEntity {

    @OnDelete(DeletePolicy.CASCADE)
    @JoinColumn(name = "STUDENT_ID", nullable = false)
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private StudentCard student;

    @JoinColumn(name = "DISCIPLINE_ID")
    @ManyToOne(fetch = FetchType.LAZY)
    private Discipline discipline;

    @Column(name = "DETECTED_DATE")
    private LocalDate detectedDate;

    @Column(name = "RESOLVED")
    private Boolean resolved = false;

    @Column(name = "NOTE", length = 1000)
    private String note;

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

    public LocalDate getDetectedDate() {
        return detectedDate;
    }

    public void setDetectedDate(LocalDate detectedDate) {
        this.detectedDate = detectedDate;
    }

    public Boolean getResolved() {
        return resolved;
    }

    public void setResolved(Boolean resolved) {
        this.resolved = resolved;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }

    @InstanceName
    @DependsOnProperties({"student", "discipline"})
    public String getInstanceName() {
        String s = student != null ? student.getFullName() : "";
        String d = discipline != null ? discipline.getName() : "";
        return s + " — " + d;
    }
}
