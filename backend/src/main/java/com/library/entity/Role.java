package com.library.entity;

public enum Role {
    ADMIN,
    LIBRARIAN,
    STUDENT,
    FACULTY,
    MEMBER;

    public boolean isStaff() {
        return this == ADMIN || this == LIBRARIAN;
    }

    public boolean isPatron() {
        return !isStaff();
    }
}
