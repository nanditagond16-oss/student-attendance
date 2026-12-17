package com.smartattendance.model;

/** Abstraction: shared identity fields are defined without choosing a concrete person type. */
public abstract class Person {
    private final long id;
    private String name;

    protected Person(long id, String name) {
        this.id = id;
        setName(name);
    }

    public long getId() { return id; }
    public String getName() { return name; }
    public void setName(String name) {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Name is required.");
        this.name = name.trim();
    }

    public abstract String getRoleLabel();
}
