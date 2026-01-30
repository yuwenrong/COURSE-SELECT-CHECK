package com.example.course_select_check.validator;

import com.example.course_select_check.model.UserSelection;
import com.example.course_select_check.model.ValidationRule;
import com.example.course_select_check.model.ValidationResult;

/**
 * 数量限制校验器
 * 校验用户选择的时段数量是否超过限制
 */
public class CountLimitValidator extends AbstractValidator {
    
    @Override
    public ValidationResult validate(UserSelection selection, ValidationRule rule) {
        ValidationResult skipResult = skipIfEmpty(selection);
        if (skipResult != null) {
            return skipResult;
        }
        
        int maxCount = rule.getMaxSelectionCount();
        if (selection.size() > maxCount) {
            return ValidationResult.failure(
                String.format("选择的时段数量(%d)超过最大允许数量(%d)", selection.size(), maxCount)
            );
        }
        
        return ValidationResult.success();
    }

    @Override
    public String getName() {
        return "CountLimitValidator";
    }
}
