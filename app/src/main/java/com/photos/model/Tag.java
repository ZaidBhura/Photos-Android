package com.photos.model;

import java.io.Serializable;

public class Tag implements Serializable {

    private static final long serialVersionUID = 1L;

    private final String name;
    private final String value;

    public Tag(String name, String value) {
        this.name  = name  == null ? "" : name.trim();
        this.value = value == null ? "" : value.trim();
    }

    public String getName()  { return name;  }
    public String getValue() { return value; }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Tag)) return false;
        Tag other = (Tag) o;
        return name.equalsIgnoreCase(other.name) && value.equalsIgnoreCase(other.value);
    }

    @Override
    public int hashCode() {
        return name.toLowerCase().hashCode() * 31 + value.toLowerCase().hashCode();
    }

    @Override
    public String toString() {
        return name + "=" + value;
    }
}
