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

/**
 * Учебный план: связь группы и дисциплины с указанием семестра изучения.
 */
@JmixEntity
@Table(name = "CURRICULUM")
@Entity
public class Curriculum extends BaseEntity {

    @JoinColumn(name = "GROUP_ID", nullable = false)
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private AcademicGroup group;

    @JoinColumn(name = "DISCIPLINE_ID", nullable = false)
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Discipline discipline;

    @Column(name = "SEMESTER")
    private Integer semester;

    public AcademicGroup getGroup() {
        return group;
    }

    public void setGroup(AcademicGroup group) {
        this.group = group;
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

    @InstanceName
    @DependsOnProperties({"group", "discipline", "semester"})
    public String getInstanceName() {
        String g = group != null ? group.getName() : "";
        String d = discipline != null ? discipline.getName() : "";
        return g + " — " + d + (semester != null ? " (" + semester + " сем.)" : "");
    }
}
