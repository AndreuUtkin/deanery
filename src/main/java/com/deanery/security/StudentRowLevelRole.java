package com.deanery.security;

import com.deanery.entity.AcademicGroup;
import com.deanery.entity.AcademicLeave;
import com.deanery.entity.Curriculum;
import com.deanery.entity.DebtList;
import com.deanery.entity.Discipline;
import com.deanery.entity.ExamSchedule;
import com.deanery.entity.Grade;
import com.deanery.entity.ProjectAssignment;
import com.deanery.entity.StudentCard;
import io.jmix.security.role.annotation.JpqlRowLevelPolicy;
import io.jmix.security.role.annotation.RowLevelRole;

/**
 * Ограничение видимости для студента: только свои данные
 * (своя карточка, свои оценки, свои дисциплины/экзамены, свой учебный план).
 */
@RowLevelRole(name = "Студент: только свои данные", code = StudentRowLevelRole.CODE)
public interface StudentRowLevelRole {

    String CODE = "student-row-level";

    @JpqlRowLevelPolicy(entityClass = StudentCard.class,
            where = "{E}.user.username = :current_user_username")
    void studentCard();

    @JpqlRowLevelPolicy(entityClass = Grade.class,
            where = "{E}.student.user.username = :current_user_username")
    void grade();

    @JpqlRowLevelPolicy(entityClass = DebtList.class,
            where = "{E}.student.user.username = :current_user_username")
    void debt();

    @JpqlRowLevelPolicy(entityClass = ProjectAssignment.class,
            where = "{E}.student.user.username = :current_user_username")
    void assignment();

    @JpqlRowLevelPolicy(entityClass = AcademicLeave.class,
            where = "{E}.student.user.username = :current_user_username")
    void leave();

    @JpqlRowLevelPolicy(entityClass = ExamSchedule.class,
            where = "{E}.group.id in (select sc.group.id from StudentCard sc where sc.user.username = :current_user_username)")
    void exam();

    @JpqlRowLevelPolicy(entityClass = Curriculum.class,
            where = "{E}.group.id in (select sc.group.id from StudentCard sc where sc.user.username = :current_user_username)")
    void curriculum();

    @JpqlRowLevelPolicy(entityClass = AcademicGroup.class,
            where = "{E}.id in (select sc.group.id from StudentCard sc where sc.user.username = :current_user_username)")
    void group();

    @JpqlRowLevelPolicy(entityClass = Discipline.class,
            where = "{E}.id in (select c.discipline.id from Curriculum c where c.group.id in " +
                    "(select sc.group.id from StudentCard sc where sc.user.username = :current_user_username))")
    void discipline();
}
