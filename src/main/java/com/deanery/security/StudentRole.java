package com.deanery.security;

import io.jmix.security.model.EntityAttributePolicyAction;
import io.jmix.security.model.EntityPolicyAction;
import io.jmix.security.role.annotation.EntityAttributePolicy;
import io.jmix.security.role.annotation.EntityPolicy;
import io.jmix.security.role.annotation.ResourceRole;
import io.jmix.security.role.annotation.SpecificPolicy;
import io.jmix.securityflowui.role.annotation.MenuPolicy;
import io.jmix.securityflowui.role.annotation.ViewPolicy;

/**
 * Роль «Студент» — только просмотр учебных данных (без изменения).
 */
@ResourceRole(name = "Студент", code = StudentRole.CODE)
public interface StudentRole {

    String CODE = "student";

    @EntityPolicy(entityName = "*", actions = {EntityPolicyAction.READ})
    @EntityAttributePolicy(entityName = "*", attributes = "*", action = EntityAttributePolicyAction.VIEW)
    void readOnly();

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
    void studentUi();
}
