package com.example.course_select_check.model;

/**
 * 季度枚举 - 定义6个季度的顺序
 */
public enum Quarter {
    SUMMER("暑", 0),
    AUTUMN_FIRST("秋上", 1),
    AUTUMN_SECOND("秋下", 2),
    WINTER("寒", 3),
    SPRING_FIRST("春上", 4),
    SPRING_SECOND("春下", 5);

    private final String name;
    private final int order;

    Quarter(String name, int order) {
        this.name = name;
        this.order = order;
    }

    public String getName() {
        return name;
    }

    public int getOrder() {
        return order;
    }

    public static Quarter fromName(String name) {
        for (Quarter q : values()) {
            if (q.name.equals(name)) {
                return q;
            }
        }
        throw new IllegalArgumentException("Unknown quarter: " + name);
    }
}
