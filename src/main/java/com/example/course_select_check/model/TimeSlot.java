package com.example.course_select_check.model;

import java.util.Objects;

/**
 * 时段节点 - 课程矩阵中的一个节点
 * 包含阶段、季度和全局排序序号
 */
public class TimeSlot implements Comparable<TimeSlot> {
    private final Phase phase;
    private final Quarter quarter;
    private final int globalOrder;

    public TimeSlot(Phase phase, Quarter quarter) {
        this.phase = phase;
        this.quarter = quarter;
        // 全局排序序号 = 阶段序号 * 6 + 季度序号
        this.globalOrder = phase.getOrder() * 6 + quarter.getOrder();
    }

    public Phase getPhase() {
        return phase;
    }

    public Quarter getQuarter() {
        return quarter;
    }

    public int getGlobalOrder() {
        return globalOrder;
    }

    /**
     * 是否与前一个时段连续
     */
    public boolean isConsecutiveWith(TimeSlot other) {
        return Math.abs(this.globalOrder - other.globalOrder) == 1;
    }

    /**
     * 是否与另一个时段在同一阶段
     */
    public boolean isSamePhase(TimeSlot other) {
        return this.phase == other.phase;
    }

    @Override
    public int compareTo(TimeSlot other) {
        return Integer.compare(this.globalOrder, other.globalOrder);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        TimeSlot timeSlot = (TimeSlot) o;
        return globalOrder == timeSlot.globalOrder;
    }

    @Override
    public int hashCode() {
        return Objects.hash(globalOrder);
    }

    @Override
    public String toString() {
        return phase.getName() + "-" + quarter.getName();
    }
}
