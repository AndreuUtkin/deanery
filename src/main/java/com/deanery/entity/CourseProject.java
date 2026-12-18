package com.deanery.entity;

import io.jmix.core.FileRef;
import io.jmix.core.metamodel.annotation.DependsOnProperties;
import io.jmix.core.metamodel.annotation.InstanceName;
import io.jmix.core.metamodel.annotation.JmixEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Lob;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/**
 * Курсовой проект (учебный). К одному проекту может быть назначено несколько студентов
 * через сущность {@link ProjectAssignment}.
 */
@JmixEntity
@Table(name = "COURSE_PROJECT")
@Entity
public class CourseProject extends BaseEntity {

    @InstanceName
    @Column(name = "TOPIC", nullable = false, length = 500)
    private String topic;

    @JoinColumn(name = "DISCIPLINE_ID")
    @ManyToOne(fetch = FetchType.LAZY)
    private Discipline discipline;

    /**
     * Ссылка на файл с требованиями к проекту.
     */
    @Column(name = "REQUIREMENTS", length = 255)
    private FileRef requirements;

    public String getTopic() {
        return topic;
    }

    public void setTopic(String topic) {
        this.topic = topic;
    }

    public Discipline getDiscipline() {
        return discipline;
    }

    public void setDiscipline(Discipline discipline) {
        this.discipline = discipline;
    }

    public FileRef getRequirements() {
        return requirements;
    }

    public void setRequirements(FileRef requirements) {
        this.requirements = requirements;
    }
}
