package com.deanery.view.vedomost;

/**
 * Строка ведомости для отображения в таблице.
 */
public class VedomostRow {

    private final String studentName;
    private final String groupName;
    private final Integer gradeValue;
    private final String controlType;
    private final String gradeDate;
    private final String teacher;
    private final String average;

    public VedomostRow(String studentName, String groupName, Integer gradeValue,
                       String controlType, String gradeDate, String teacher, String average) {
        this.studentName = studentName;
        this.groupName = groupName;
        this.gradeValue = gradeValue;
        this.controlType = controlType;
        this.gradeDate = gradeDate;
        this.teacher = teacher;
        this.average = average;
    }

    public String getStudentName() {
        return studentName;
    }

    public String getGroupName() {
        return groupName;
    }

    public Integer getGradeValue() {
        return gradeValue;
    }

    public String getControlType() {
        return controlType;
    }

    public String getGradeDate() {
        return gradeDate;
    }

    public String getTeacher() {
        return teacher;
    }

    public String getAverage() {
        return average;
    }
}
