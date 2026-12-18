package com.deanery.view.vedomost;

import java.util.Map;
import java.util.UUID;

/**
 * Строка ведомости: студент и его оценки по дисциплинам (по идентификатору дисциплины).
 */
public class VedomostRow {

    private final String studentName;
    private final Map<UUID, Integer> scores;

    public VedomostRow(String studentName, Map<UUID, Integer> scores) {
        this.studentName = studentName;
        this.scores = scores;
    }

    public String getStudentName() {
        return studentName;
    }

    public Integer getScore(UUID disciplineId) {
        return scores.get(disciplineId);
    }
}
