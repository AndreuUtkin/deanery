package com.deanery.entity;

import io.jmix.core.metamodel.annotation.InstanceName;
import io.jmix.core.metamodel.annotation.JmixEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/**
 * Дисциплина.
 */
@JmixEntity
@Table(name = "DISCIPLINE")
@Entity
public class Discipline extends BaseEntity {

    @InstanceName
    @Column(name = "NAME", nullable = false, length = 255)
    private String name;

    @Column(name = "DEPARTMENT", length = 255)
    private String department;

    /**
     * Трудоёмкость в академических часах.
     */
    @Column(name = "WORKLOAD")
    private Integer workload;

    @Column(name = "SEMESTER")
    private Integer semester;

    /**
     * Преподаватель дисциплины (учётная запись). Используется для row-level доступа.
     */
    @JoinColumn(name = "TEACHER_ID")
    @ManyToOne(fetch = FetchType.LAZY)
    private User teacher;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public Integer getWorkload() {
        return workload;
    }

    public void setWorkload(Integer workload) {
        this.workload = workload;
    }

    public Integer getSemester() {
        return semester;
    }

    public void setSemester(Integer semester) {
        this.semester = semester;
    }

    public User getTeacher() {
        return teacher;
    }

    public void setTeacher(User teacher) {
        this.teacher = teacher;
    }
}
