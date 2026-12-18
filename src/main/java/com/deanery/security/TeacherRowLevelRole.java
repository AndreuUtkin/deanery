package com.deanery.security;

import com.deanery.entity.AcademicGroup;
import com.deanery.entity.AcademicLeave;
import com.deanery.entity.CourseProject;
import com.deanery.entity.Curriculum;
import com.deanery.entity.DebtList;
import com.deanery.entity.Discipline;
import com.deanery.entity.ExamSchedule;
import com.deanery.entity.Grade;
import com.deanery.entity.StudentCard;
import io.jmix.security.role.annotation.JpqlRowLevelPolicy;
import io.jmix.security.role.annotation.RowLevelRole;

/**
 * Ограничение видимости для преподавателя: только свои дисциплины,
 * их оценки, экзамены, курсовые и студенты.
 */
@RowLevelRole(name = "Преподаватель: только свои предметы", code = TeacherRowLevelRole.CODE)
public interface TeacherRowLevelRole {

    String CODE = "teacher-row-level";

    @JpqlRowLevelPolicy(entityClass = Discipline.class,
            where = "{E}.teacher.username = :current_user_username")
    void discipline();

    @JpqlRowLevelPolicy(entityClass = Grade.class,
            where = "{E}.discipline.teacher.username = :current_user_username")
    void grade();

    @JpqlRowLevelPolicy(entityClass = ExamSchedule.class,
            where = "{E}.discipline.teacher.username = :current_user_username")
    void exam();

    @JpqlRowLevelPolicy(entityClass = Curriculum.class,
            where = "{E}.discipline.teacher.username = :current_user_username")
    void curriculum();

    @JpqlRowLevelPolicy(entityClass = CourseProject.class,
            where = "{E}.discipline.teacher.username = :current_user_username")
    void courseProject();

    @JpqlRowLevelPolicy(entityClass = DebtList.class,
            where = "{E}.discipline.teacher.username = :current_user_username")
    void debt();

    @JpqlRowLevelPolicy(entityClass = StudentCard.class,
            where = "{E}.group.id in (select c.group.id from Curriculum c where c.discipline.teacher.username = :current_user_username)")
    void studentCard();

    @JpqlRowLevelPolicy(entityClass = AcademicGroup.class,
            where = "{E}.id in (select c.group.id from Curriculum c where c.discipline.teacher.username = :current_user_username)")
    void group();

    @JpqlRowLevelPolicy(entityClass = AcademicLeave.class,
            where = "{E}.student.group.id in (select c.group.id from Curriculum c where c.discipline.teacher.username = :current_user_username)")
    void leave();
}
