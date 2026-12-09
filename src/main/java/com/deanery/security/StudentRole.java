package com.deanery.security;

import com.deanery.entity.CalendarEvent;
import com.deanery.entity.Discipline;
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
 * Роль Student: только веб-интерфейс (scope UI) и только просмотр
 * ведомости и оценок — без права создавать/изменять данные.
 */
@ResourceRole(name = "Student", code = StudentRole.CODE, scope = SecurityScope.UI)
public interface StudentRole {

    String CODE = "student";

    @ViewPolicy(viewIds = {"Grade.list", "Grade.detail", "CalendarView"})
    @MenuPolicy(menuIds = {"Grade.list", "CalendarView"})
    void screens();

    @EntityPolicy(entityClass = Student.class, actions = EntityPolicyAction.READ)
    @EntityAttributePolicy(entityClass = Student.class, attributes = "*", action = EntityAttributePolicyAction.VIEW)
    void student();

    @EntityPolicy(entityClass = StudentGroup.class, actions = EntityPolicyAction.READ)
    @EntityAttributePolicy(entityClass = StudentGroup.class, attributes = "*", action = EntityAttributePolicyAction.VIEW)
    void studentGroup();

    @EntityPolicy(entityClass = Discipline.class, actions = EntityPolicyAction.READ)
    @EntityAttributePolicy(entityClass = Discipline.class, attributes = "*", action = EntityAttributePolicyAction.VIEW)
    void discipline();

    @EntityPolicy(entityClass = Grade.class, actions = EntityPolicyAction.READ)
    @EntityAttributePolicy(entityClass = Grade.class, attributes = "*", action = EntityAttributePolicyAction.VIEW)
    void grade();

    @EntityPolicy(entityClass = CalendarEvent.class, actions = EntityPolicyAction.READ)
    @EntityAttributePolicy(entityClass = CalendarEvent.class, attributes = "*", action = EntityAttributePolicyAction.VIEW)
    void calendarEvent();
}
