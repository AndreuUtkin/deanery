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
@Table(name = "ACADEMIC_GROUP")
@Entity
public class AcademicGroup extends BaseEntity {

    @InstanceName
    @Column(name = "NAME", nullable = false, length = 100)
    private String name;

    @Column(name = "ENROLLMENT_YEAR")
    private Integer enrollmentYear;

    @Column(name = "CURATOR", length = 255)
    private String curator;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Integer getEnrollmentYear() {
        return enrollmentYear;
    }

    public void setEnrollmentYear(Integer enrollmentYear) {
        this.enrollmentYear = enrollmentYear;
    }

    public String getCurator() {
        return curator;
    }

    public void setCurator(String curator) {
        this.curator = curator;
    }
}
