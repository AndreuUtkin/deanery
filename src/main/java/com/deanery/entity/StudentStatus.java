package com.deanery.entity;

import io.jmix.core.metamodel.datatype.EnumClass;

/**
 * Статус студента.
 */
public enum StudentStatus implements EnumClass<String> {

    ACTIVE("ACTIVE", "Обучается"),
    ACADEMIC_LEAVE("ACADEMIC_LEAVE", "В академическом отпуске"),
    EXPELLED("EXPELLED", "Отчислен"),
    GRADUATED("GRADUATED", "Выпускник");

    private final String id;
    private final String caption;

    StudentStatus(String id, String caption) {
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

    public static StudentStatus fromId(String id) {
        for (StudentStatus value : values()) {
            if (value.id.equals(id)) {
                return value;
            }
        }
        return null;
    }
}
