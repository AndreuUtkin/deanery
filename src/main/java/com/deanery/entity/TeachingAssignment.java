package com.deanery.entity;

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
 * Назначение преподавателя: кто (User) ведёт какую дисциплину у какой группы.
 * Определяет «свои предметы» и «свои группы» для роли Teacher.
 */
@JmixEntity
@Table(name = "TEACHING_ASSIGNMENT")
@Entity
public class TeachingAssignment extends BaseEntity {

    @JoinColumn(name = "TEACHER_ID", nullable = false)
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private User teacher;

    @JoinColumn(name = "DISCIPLINE_ID", nullable = false)
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Discipline discipline;

    @JoinColumn(name = "GROUP_ID", nullable = false)
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private StudentGroup group;

    @Column(name = "SEMESTER")
    private Integer semester;

    public User getTeacher() {
        return teacher;
    }

    public void setTeacher(User teacher) {
        this.teacher = teacher;
    }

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

    public Integer getSemester() {
        return semester;
    }

    public void setSemester(Integer semester) {
        this.semester = semester;
    }

    @InstanceName
    @DependsOnProperties({"teacher", "discipline", "group"})
    public String getInstanceName() {
        String teacherName = teacher != null ? teacher.getUsername() : "";
        String disciplineName = discipline != null ? discipline.getName() : "";
        String groupName = group != null ? group.getName() : "";
        return teacherName + ": " + disciplineName + " (" + groupName + ")";
    }
}
