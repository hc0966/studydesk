package com.studydesk.model;

/**
 * Task priority. The database stores the enum name (LOW / MEDIUM / HIGH),
 * while the UI displays the Chinese label.
 */
public enum Priority {
    LOW("低", 1),
    MEDIUM("中", 2),
    HIGH("高", 3);

    private final String label;
    private final int weight;

    Priority(String label, int weight) {
        this.label = label;
        this.weight = weight;
    }

    public String getLabel() {
        return label;
    }

    public int getWeight() {
        return weight;
    }

    /**
     * Converts a database value to an enum, tolerating null/unknown values
     * so that an old database cannot crash the application.
     */
    public static Priority fromDatabase(String value) {
        if (value == null) {
            return MEDIUM;
        }
        try {
            return Priority.valueOf(value);
        } catch (IllegalArgumentException ex) {
            return MEDIUM;
        }
    }

    @Override
    public String toString() {
        return label;
    }
}
