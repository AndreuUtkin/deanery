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
 * Академическая задолженность студента.
 */
@JmixEntity
@Table(name = "DEBT")
@Entity
public class Debt extends BaseEntity {

    @OnDelete(DeletePolicy.CASCADE)
    @JoinColumn(name = "STUDENT_ID", nullable = false)
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Student student;

    @JoinColumn(name = "DISCIPLINE_ID", nullable = false)
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Discipline discipline;

    @Column(name = "SEMESTER")
    private Integer semester;

    @Column(name = "KIND", length = 50)
    private String kind;

    @Column(name = "DETECTED_DATE")
    private LocalDate detectedDate;

    @Column(name = "RESOLVED")
    private Boolean resolved = false;

    @Column(name = "NOTE", length = 1000)
    private String note;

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

    public DebtKind getKind() {
        return kind == null ? null : DebtKind.fromId(kind);
    }

    public void setKind(DebtKind kind) {
        this.kind = kind == null ? null : kind.getId();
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
    @DependsOnProperties({"student", "discipline", "kind"})
    public String getInstanceName() {
        String studentName = student != null ? student.getFullName() : "";
        String disciplineName = discipline != null ? discipline.getName() : "";
        return studentName + " — " + disciplineName;
    }
}
