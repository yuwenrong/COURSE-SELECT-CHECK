package com.example.course_select_check.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 用户选择的时段集合
 */
public class UserSelection {
    private final List<TimeSlot> selectedSlots;

    public UserSelection(List<TimeSlot> selectedSlots) {
        // 排序后存储
        List<TimeSlot> sorted = new ArrayList<>(selectedSlots);
        Collections.sort(sorted);
        this.selectedSlots = Collections.unmodifiableList(sorted);
    }

    public List<TimeSlot> getSelectedSlots() {
        return selectedSlots;
    }

    public int size() {
        return selectedSlots.size();
    }

    public boolean isEmpty() {
        return selectedSlots.isEmpty();
    }

    public TimeSlot getFirst() {
        return selectedSlots.isEmpty() ? null : selectedSlots.get(0);
    }

    public TimeSlot getLast() {
        return selectedSlots.isEmpty() ? null : selectedSlots.get(selectedSlots.size() - 1);
    }

    public TimeSlot get(int index) {
        return selectedSlots.get(index);
    }
}
