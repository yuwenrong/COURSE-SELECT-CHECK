package com.example.course_select_check.model;

/**
 * 阶段枚举 - 定义C1-C3三个阶段的顺序
 */
public enum Phase {
    C1("C1", 0),
    C2("C2", 1),
    C3("C3", 2);

    private final String name;
    private final int order;

    Phase(String name, int order) {
        this.name = name;
        this.order = order;
    }

    public String getName() {
        return name;
    }

    public int getOrder() {
        return order;
    }

    public static Phase fromName(String name) {
        for (Phase p : values()) {
            if (p.name.equals(name)) {
                return p;
            }
        }
        throw new IllegalArgumentException("Unknown phase: " + name);
    }
}
