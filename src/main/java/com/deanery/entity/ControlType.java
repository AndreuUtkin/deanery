package com.deanery.entity;

import io.jmix.core.metamodel.datatype.EnumClass;

/**
 * Вид аттестации по дисциплине.
 */
public enum ControlType implements EnumClass<String> {

    EXAM("EXAM", "Экзамен"),
    CREDIT("CREDIT", "Зачёт"),
    DIFFERENTIATED_CREDIT("DIFF_CREDIT", "Дифференцированный зачёт"),
    COURSEWORK("COURSEWORK", "Курсовая работа");

    private final String id;
    private final String caption;

    ControlType(String id, String caption) {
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

    public static ControlType fromId(String id) {
        for (ControlType value : values()) {
            if (value.id.equals(id)) {
                return value;
            }
        }
        return null;
    }
}
