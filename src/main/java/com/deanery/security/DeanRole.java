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
 * Роль «Декан» — полный доступ к учебным данным и экранам,
 * без доступа к управлению пользователями (экраны User.* не разрешены).
 */
@ResourceRole(name = "Декан", code = DeanRole.CODE)
public interface DeanRole {

    String CODE = "dean";

    @EntityPolicy(entityName = "*", actions = {EntityPolicyAction.ALL})
    @EntityAttributePolicy(entityName = "*", attributes = "*", action = EntityAttributePolicyAction.MODIFY)
    @MenuPolicy(menuIds = "*")
    @SpecificPolicy(resources = "ui.loginToUi")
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
    void deanAccess();
}
