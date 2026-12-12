package ru.ngueu.autosalon.domain;

/** Роль пользователя системы. */
public enum UserRole {
    ADMIN("Администратор"),
    MANAGER("Менеджер"),
    VIEWER("Наблюдатель");

    private final String label;

    UserRole(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
