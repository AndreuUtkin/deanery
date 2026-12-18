package com.deanery.security;

import com.deanery.entity.Grade;
import io.jmix.security.model.EntityAttributePolicyAction;
import io.jmix.security.model.EntityPolicyAction;
import io.jmix.security.role.annotation.EntityAttributePolicy;
import io.jmix.security.role.annotation.EntityPolicy;
import io.jmix.security.role.annotation.ResourceRole;
import io.jmix.security.role.annotation.SpecificPolicy;
import io.jmix.securityflowui.role.annotation.MenuPolicy;
import io.jmix.securityflowui.role.annotation.ViewPolicy;

/**
 * Роль «Преподаватель» — просмотр учебных данных и выставление оценок.
 * Изменять можно только оценки (Grade); остальные сущности — только чтение.
 */
@ResourceRole(name = "Преподаватель", code = TeacherRole.CODE)
public interface TeacherRole {

    String CODE = "teacher";

    @EntityPolicy(entityName = "*", actions = {EntityPolicyAction.READ})
    @EntityAttributePolicy(entityName = "*", attributes = "*", action = EntityAttributePolicyAction.VIEW)
    void readAll();

    @EntityPolicy(entityClass = Grade.class, actions = {EntityPolicyAction.ALL})
    @EntityAttributePolicy(entityClass = Grade.class, attributes = "*", action = EntityAttributePolicyAction.MODIFY)
    void editGrades();

    @ViewPolicy(viewIds = {
            "MainView", "LoginView", "VedomostView", "CalendarView",
            "AcademicGroup.list", "AcademicGroup.detail",
            "StudentCard.list", "StudentCard.detail",
            "Discipline.list", "Discipline.detail",
            "Curriculum.list", "Curriculum.detail",
            "Grade.list", "Grade.detail",
            "CourseProject.list", "CourseProject.detail",
            "ProjectAssignment.list", "ProjectAssignment.detail",
            "DebtList.list", "DebtList.detail",
            "ExamSchedule.list", "ExamSchedule.detail",
            "AcademicLeave.list", "AcademicLeave.detail"
    })
    @MenuPolicy(menuIds = "*")
    @SpecificPolicy(resources = "ui.loginToUi")
    void teacherUi();
}
