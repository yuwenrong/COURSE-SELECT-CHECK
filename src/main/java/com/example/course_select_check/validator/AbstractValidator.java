package com.example.course_select_check.validator;

import com.example.course_select_check.model.UserSelection;
import com.example.course_select_check.model.ValidationResult;

/**
 * 抽象校验器 - 提供基础校验逻辑
 */
public abstract class AbstractValidator implements CourseValidator {
    
    /**
     * 如果为空则直接通过
     */
    protected ValidationResult skipIfEmpty(UserSelection selection) {
        if (selection == null || selection.isEmpty()) {
            return ValidationResult.success();
        }
        return null;
    }
    
    /**
     * 检查列表是否连续
     */
    protected boolean isConsecutive(UserSelection selection) {
        if (selection.size() <= 1) {
            return true;
        }
        for (int i = 1; i < selection.size(); i++) {
            if (!selection.get(i).isConsecutiveWith(selection.get(i - 1))) {
                return false;
            }
        }
        return true;
    }
}
