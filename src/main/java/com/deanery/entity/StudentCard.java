package com.deanery.entity;

import io.jmix.core.DeletePolicy;
import io.jmix.core.entity.annotation.OnDelete;
import io.jmix.core.metamodel.annotation.DependsOnProperties;
import io.jmix.core.metamodel.annotation.InstanceName;
import io.jmix.core.metamodel.annotation.JmixEntity;
import io.jmix.core.metamodel.annotation.JmixProperty;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.util.List;

/**
 * Студенческая карточка. Содержит вычисляемый атрибут «Средний балл».
 */
@JmixEntity
@Table(name = "STUDENT_CARD")
@Entity
public class StudentCard extends BaseEntity {

    @JoinColumn(name = "GROUP_ID")
    @ManyToOne(fetch = FetchType.LAZY)
    private AcademicGroup group;

    @Column(name = "LAST_NAME", nullable = false, length = 100)
    private String lastName;

    @Column(name = "FIRST_NAME", nullable = false, length = 100)
    private String firstName;

    @Column(name = "MIDDLE_NAME", length = 100)
    private String middleName;

    @Column(name = "SCHOLARSHIP", precision = 12, scale = 2)
    private BigDecimal scholarship;

    @Column(name = "BENEFITS", length = 1000)
    private String benefits;

    /**
     * Учётная запись студента (для ограничения видимости «только свои данные»).
     */
    @JoinColumn(name = "USER_ID")
    @ManyToOne(fetch = FetchType.LAZY)
    private User user;

    @OnDelete(DeletePolicy.CASCADE)
    @OneToMany(mappedBy = "student")
    private List<Grade> grades;

    public AcademicGroup getGroup() {
        return group;
    }

    public void setGroup(AcademicGroup group) {
        this.group = group;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getMiddleName() {
        return middleName;
    }

    public void setMiddleName(String middleName) {
        this.middleName = middleName;
    }

    public BigDecimal getScholarship() {
        return scholarship;
    }

    public void setScholarship(BigDecimal scholarship) {
        this.scholarship = scholarship;
    }

    public String getBenefits() {
        return benefits;
    }

    public void setBenefits(String benefits) {
        this.benefits = benefits;
    }

    public List<Grade> getGrades() {
        return grades;
    }

    public void setGrades(List<Grade> grades) {
        this.grades = grades;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    /**
     * Вычисляемый (неперсистентный) атрибут — средний балл по всем оценкам студента.
     * Пересчитывается при изменении коллекции оценок.
     */
    @JmixProperty
    @DependsOnProperties({"grades"})
    public Double getAverageGrade() {
        if (grades == null || grades.isEmpty()) {
            return null;
        }
        int sum = 0;
        int count = 0;
        for (Grade grade : grades) {
            if (grade.getScore() != null) {
                sum += grade.getScore();
                count++;
            }
        }
        return count == 0 ? null : (double) sum / count;
    }

    @InstanceName
    @DependsOnProperties({"lastName", "firstName", "middleName"})
    public String getFullName() {
        StringBuilder sb = new StringBuilder();
        if (lastName != null) {
            sb.append(lastName);
        }
        if (firstName != null) {
            if (sb.length() > 0) sb.append(' ');
            sb.append(firstName);
        }
        if (middleName != null && !middleName.isBlank()) {
            if (sb.length() > 0) sb.append(' ');
            sb.append(middleName);
        }
        return sb.toString();
    }
}
