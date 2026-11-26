package com.deanery.entity;

import io.jmix.core.metamodel.datatype.EnumClass;

/**
 * Вид задолженности.
 */
public enum DebtKind implements EnumClass<String> {

    EXAM("EXAM", "Задолженность по экзамену"),
    CREDIT("CREDIT", "Задолженность по зачёту"),
    COURSEWORK("COURSEWORK", "Задолженность по курсовой работе");

    private final String id;
    private final String caption;

    DebtKind(String id, String caption) {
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

    public static DebtKind fromId(String id) {
        for (DebtKind value : values()) {
            if (value.id.equals(id)) {
                return value;
            }
        }
        return null;
    }
}
