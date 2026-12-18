package com.deanery.entity;

import io.jmix.core.metamodel.datatype.EnumClass;

/**
 * Статус выполнения курсового проекта.
 */
public enum ProjectStatus implements EnumClass<String> {

    ISSUED("ISSUED", "Выдан"),
    IN_PROGRESS("IN_PROGRESS", "В работе"),
    DEFENDED("DEFENDED", "Защищён");

    private final String id;
    private final String caption;

    ProjectStatus(String id, String caption) {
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

    public static ProjectStatus fromId(String id) {
        for (ProjectStatus value : values()) {
            if (value.id.equals(id)) {
                return value;
            }
        }
        return null;
    }
}
