package com.deanery.security;

import com.deanery.entity.Discipline;
import com.deanery.entity.Exam;
import com.deanery.entity.Grade;
import com.deanery.entity.Student;
import com.deanery.entity.StudentGroup;
import io.jmix.security.role.annotation.JpqlRowLevelPolicy;
import io.jmix.security.role.annotation.RowLevelRole;

/**
 * Ограничение строк для роли Teacher: преподаватель видит только те дисциплины,
 * группы и студентов, которые закреплены за ним в TeachingAssignment.
 */
@RowLevelRole(name = "Teacher (own subjects)", code = TeacherRowLevelRole.CODE)
public interface TeacherRowLevelRole {

    String CODE = "teacher-rows";

    String OWN_DISCIPLINES =
            "{E}.id in (select ta.discipline.id from TeachingAssignment ta " +
            "where ta.teacher.username = :current_user_username)";
    String OWN_GROUPS =
            "{E}.id in (select ta.group.id from TeachingAssignment ta " +
            "where ta.teacher.username = :current_user_username)";
    String STUDENTS_OF_OWN_GROUPS =
            "{E}.group.id in (select ta.group.id from TeachingAssignment ta " +
            "where ta.teacher.username = :current_user_username)";
    String GRADES_OF_OWN_DISCIPLINES =
            "{E}.discipline.id in (select ta.discipline.id from TeachingAssignment ta " +
            "where ta.teacher.username = :current_user_username)";

    @JpqlRowLevelPolicy(entityClass = Discipline.class, where = OWN_DISCIPLINES)
    void discipline();

    @JpqlRowLevelPolicy(entityClass = StudentGroup.class, where = OWN_GROUPS)
    void group();

    @JpqlRowLevelPolicy(entityClass = Student.class, where = STUDENTS_OF_OWN_GROUPS)
    void student();

    @JpqlRowLevelPolicy(entityClass = Grade.class, where = GRADES_OF_OWN_DISCIPLINES)
    void grade();

    @JpqlRowLevelPolicy(entityClass = Exam.class, where = GRADES_OF_OWN_DISCIPLINES)
    void exam();
}
