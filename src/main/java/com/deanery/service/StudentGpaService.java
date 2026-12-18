package com.deanery.service;

import com.deanery.entity.Grade;
import com.deanery.entity.StudentCard;
import io.jmix.core.DataManager;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Сервис вычисления среднего балла студента.
 */
@Service
public class StudentGpaService {

    private final DataManager dataManager;

    public StudentGpaService(DataManager dataManager) {
        this.dataManager = dataManager;
    }

    public List<Grade> getGrades(StudentCard student) {
        return dataManager.load(Grade.class)
                .query("select g from Grade g where g.student = :student and g.score is not null")
                .parameter("student", student)
                .list();
    }

    public Double calculateAverageGrade(StudentCard student) {
        int sum = 0;
        int count = 0;
        for (Grade grade : getGrades(student)) {
            if (grade.getScore() != null) {
                sum += grade.getScore();
                count++;
            }
        }
        return count == 0 ? null : (double) sum / count;
    }

    public String formatAverage(Double average) {
        return average == null ? "—" : String.format("%.2f", average);
    }

    @Transactional(readOnly = true)
    public boolean hasDebt(StudentCard student) {
        Long count = dataManager.loadValue(
                        "select count(g) from Grade g where g.student = :student and g.score < 3", Long.class)
                .parameter("student", student)
                .one();
        return count != null && count > 0;
    }
}
