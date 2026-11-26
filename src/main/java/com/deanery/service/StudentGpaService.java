package com.deanery.service;

import com.deanery.entity.Grade;
import com.deanery.entity.Student;
import com.deanery.entity.StudentGroup;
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

    /**
     * Возвращает список всех оценок студента (с непустым значением).
     */
    public List<Grade> getGrades(Student student) {
        return dataManager.load(Grade.class)
                .query("select g from Grade g where g.student = :student and g.value is not null order by g.gradeDate desc")
                .parameter("student", student)
                .list();
    }

    /**
     * Средний балл студента по всем дисциплинам (арифметическое среднее оценок).
     * Возвращает {@code null}, если оценок нет.
     */
    public Double calculateAverageGrade(Student student) {
        return calculateAverage(getGrades(student));
    }

    /**
     * Средний балл по группе за указанный семестр (если semester == null — за всё время).
     */
    public Double calculateGroupAverage(StudentGroup group, Integer semester) {
        StringBuilder query = new StringBuilder(
                "select g from Grade g where g.student.group = :group and g.value is not null");
        if (semester != null) {
            query.append(" and g.semester = :semester");
        }
        var loader = dataManager.load(Grade.class)
                .query(query.toString())
                .parameter("group", group);
        if (semester != null) {
            loader = loader.parameter("semester", semester);
        }
        return calculateAverage(loader.list());
    }

    private Double calculateAverage(List<Grade> grades) {
        int sum = 0;
        int count = 0;
        for (Grade grade : grades) {
            Integer value = grade.getValue();
            if (value != null) {
                sum += value;
                count++;
            }
        }
        return count == 0 ? null : (double) sum / count;
    }

    /**
     * Форматирует средний балл для отображения.
     */
    public String formatAverage(Double average) {
        if (average == null) {
            return "—";
        }
        return String.format("%.2f", average);
    }

    /**
     * Признак наличия задолженности у студента (есть неудовлетворительная оценка).
     */
    @Transactional(readOnly = true)
    public boolean hasDebt(Student student) {
        Long count = dataManager.loadValue(
                        "select count(g) from Grade g where g.student = :student and g.value < 3", Long.class)
                .parameter("student", student)
                .one();
        return count != null && count > 0;
    }
}
