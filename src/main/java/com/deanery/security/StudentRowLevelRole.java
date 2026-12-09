package com.deanery.security;

import com.deanery.entity.Grade;
import com.deanery.entity.Student;
import io.jmix.security.role.annotation.JpqlRowLevelPolicy;
import io.jmix.security.role.annotation.RowLevelRole;

/**
 * Ограничение строк для роли Student: пользователь видит только
 * собственную запись студента и только свои оценки.
 */
@RowLevelRole(name = "Student (own data)", code = StudentRowLevelRole.CODE)
public interface StudentRowLevelRole {

    String CODE = "student-rows";

    @JpqlRowLevelPolicy(
            entityClass = Student.class,
            where = "{E}.user.username = :current_user_username")
    void ownStudent();

    @JpqlRowLevelPolicy(
            entityClass = Grade.class,
            where = "{E}.student.user.username = :current_user_username")
    void ownGrades();
}
