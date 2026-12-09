package com.deanery.security;

import com.deanery.entity.CalendarEvent;
import com.deanery.entity.Discipline;
import com.deanery.entity.Exam;
import com.deanery.entity.Grade;
import com.deanery.entity.Student;
import com.deanery.entity.StudentGroup;
import io.jmix.security.model.EntityAttributePolicyAction;
import io.jmix.security.model.EntityPolicyAction;
import io.jmix.security.model.SecurityScope;
import io.jmix.security.role.annotation.EntityAttributePolicy;
import io.jmix.security.role.annotation.EntityPolicy;
import io.jmix.security.role.annotation.ResourceRole;
import io.jmix.securityflowui.role.annotation.MenuPolicy;
import io.jmix.securityflowui.role.annotation.ViewPolicy;

/**
 * Роль Teacher: преподаватель. Может ставить оценки и назначать экзамены,
 * видеть ведомость и календарь. Ограничение «только свои предметы и группы»
 * задаётся отдельной row-level ролью {@link TeacherRowLevelRole}.
 */
@ResourceRole(name = "Teacher", code = TeacherRole.CODE, scope = SecurityScope.UI)
public interface TeacherRole {

    String CODE = "teacher";

    @ViewPolicy(viewIds = {"VedomostView", "Grade.list", "Grade.detail", "Exam.list", "Exam.detail",
            "CalendarView", "Student.list", "Student.detail", "Discipline.list", "Discipline.detail",
            "StudentGroup.list", "StudentGroup.detail"})
    @MenuPolicy(menuIds = {"VedomostView", "Grade.list", "Exam.list", "CalendarView",
            "Student.list", "Discipline.list", "StudentGroup.list"})
    void screens();

    @EntityPolicy(entityClass = Grade.class, actions = EntityPolicyAction.ALL)
    @EntityAttributePolicy(entityClass = Grade.class, attributes = "*", action = EntityAttributePolicyAction.MODIFY)
    void grade();

    @EntityPolicy(entityClass = Exam.class, actions = EntityPolicyAction.ALL)
    @EntityAttributePolicy(entityClass = Exam.class, attributes = "*", action = EntityAttributePolicyAction.MODIFY)
    void exam();

    @EntityPolicy(entityClass = CalendarEvent.class, actions = EntityPolicyAction.ALL)
    @EntityAttributePolicy(entityClass = CalendarEvent.class, attributes = "*", action = EntityAttributePolicyAction.MODIFY)
    void calendarEvent();

    @EntityPolicy(entityClass = Student.class, actions = EntityPolicyAction.READ)
    @EntityAttributePolicy(entityClass = Student.class, attributes = "*", action = EntityAttributePolicyAction.VIEW)
    void student();

    @EntityPolicy(entityClass = StudentGroup.class, actions = EntityPolicyAction.READ)
    @EntityAttributePolicy(entityClass = StudentGroup.class, attributes = "*", action = EntityAttributePolicyAction.VIEW)
    void studentGroup();

    @EntityPolicy(entityClass = Discipline.class, actions = EntityPolicyAction.READ)
    @EntityAttributePolicy(entityClass = Discipline.class, attributes = "*", action = EntityAttributePolicyAction.VIEW)
    void discipline();
}
