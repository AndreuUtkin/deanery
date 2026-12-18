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
 * Назначение курсового проекта студенту с указанием статуса выполнения.
 */
@JmixEntity
@Table(name = "PROJECT_ASSIGNMENT")
@Entity
public class ProjectAssignment extends BaseEntity {

    @OnDelete(DeletePolicy.CASCADE)
    @JoinColumn(name = "STUDENT_ID", nullable = false)
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private StudentCard student;

    @JoinColumn(name = "COURSE_PROJECT_ID", nullable = false)
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private CourseProject courseProject;

    @Column(name = "STATUS", length = 50)
    private String status = ProjectStatus.ISSUED.getId();

    public StudentCard getStudent() {
        return student;
    }

    public void setStudent(StudentCard student) {
        this.student = student;
    }

    public CourseProject getCourseProject() {
        return courseProject;
    }

    public void setCourseProject(CourseProject courseProject) {
        this.courseProject = courseProject;
    }

    public ProjectStatus getStatus() {
        return status == null ? null : ProjectStatus.fromId(status);
    }

    public void setStatus(ProjectStatus status) {
        this.status = status == null ? null : status.getId();
    }

    @InstanceName
    @DependsOnProperties({"student", "courseProject"})
    public String getInstanceName() {
        String s = student != null ? student.getFullName() : "";
        String t = courseProject != null ? courseProject.getTopic() : "";
        return s + " — " + t;
    }
}
