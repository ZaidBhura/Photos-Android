package com.photos.model;

import java.io.Serializable;

public class TagType implements Serializable {

    private static final long serialVersionUID = 1L;

    private final String  name;
    private final boolean allowMultipleValues;

    public TagType(String name, boolean allowMultipleValues) {
        this.name               = name;
        this.allowMultipleValues = allowMultipleValues;
    }

    public String  getName()               { return name;                }
    public boolean isAllowMultipleValues() { return allowMultipleValues; }

    @Override
    public String toString() { return name; }
}
