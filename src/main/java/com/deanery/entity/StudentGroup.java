package com.deanery.entity;

import io.jmix.core.metamodel.annotation.InstanceName;
import io.jmix.core.metamodel.annotation.JmixEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

/**
 * Учебная группа.
 */
@JmixEntity
@Table(name = "STUDENT_GROUP")
@Entity
public class StudentGroup extends BaseEntity {

    @InstanceName
    @Column(name = "NAME", nullable = false, length = 100)
    private String name;

    @Column(name = "COURSE_YEAR")
    private Integer courseYear;

    @Column(name = "SPECIALTY", length = 255)
    private String specialty;

    @Column(name = "FACULTY", length = 255)
    private String faculty;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Integer getCourseYear() {
        return courseYear;
    }

    public void setCourseYear(Integer courseYear) {
        this.courseYear = courseYear;
    }

    public String getSpecialty() {
        return specialty;
    }

    public void setSpecialty(String specialty) {
        this.specialty = specialty;
    }

    public String getFaculty() {
        return faculty;
    }

    public void setFaculty(String faculty) {
        this.faculty = faculty;
    }
}
