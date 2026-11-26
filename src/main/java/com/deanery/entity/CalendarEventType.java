package com.deanery.entity;

import io.jmix.core.metamodel.datatype.EnumClass;

/**
 * Тип события календаря.
 */
public enum CalendarEventType implements EnumClass<String> {

    EXAM("EXAM", "Экзамен"),
    COURSEWORK_DEADLINE("COURSEWORK_DEADLINE", "Срок сдачи курсовой"),
    OTHER("OTHER", "Прочее");

    private final String id;
    private final String caption;

    CalendarEventType(String id, String caption) {
        this.id = id;
        this.caption = caption;
    }

    @Override
    public String getId() {
        return id;
    }

    public String getCaption() {
        return caption;
    }

    public static CalendarEventType fromId(String id) {
        for (CalendarEventType value : values()) {
            if (value.id.equals(id)) {
                return value;
            }
        }
        return null;
    }
}
