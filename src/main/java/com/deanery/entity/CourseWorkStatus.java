package com.deanery.entity;

import io.jmix.core.metamodel.datatype.EnumClass;

/**
 * Статус курсового проекта.
 */
public enum CourseWorkStatus implements EnumClass<String> {

    ASSIGNED("ASSIGNED", "Назначен"),
    SUBMITTED("SUBMITTED", "Сдан на проверку"),
    DEFENDED("DEFENDED", "Защищён"),
    FAILED("FAILED", "Не защищён");

    private final String id;
    private final String caption;

    CourseWorkStatus(String id, String caption) {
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

    public static CourseWorkStatus fromId(String id) {
        for (CourseWorkStatus value : values()) {
            if (value.id.equals(id)) {
                return value;
            }
        }
        return null;
    }
}
