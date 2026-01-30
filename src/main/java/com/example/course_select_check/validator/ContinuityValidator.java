package com.example.course_select_check.validator;

import com.example.course_select_check.model.UserSelection;
import com.example.course_select_check.model.ValidationRule;
import com.example.course_select_check.model.ValidationResult;

/**
 * 连续性校验器
 * 校验用户选择的时段是否连续，不允许跳着选
 */
public class ContinuityValidator extends AbstractValidator {
    
    @Override
    public ValidationResult validate(UserSelection selection, ValidationRule rule) {
        // 如果规则不禁止跳着选，直接通过
        if (!rule.isForbidSkipSelection()) {
            return ValidationResult.success();
        }
        
        ValidationResult skipResult = skipIfEmpty(selection);
        if (skipResult != null) {
            return skipResult;
        }
        
        if (!isConsecutive(selection)) {
            return ValidationResult.failure("时段选择必须连续，不允许跳着选择");
        }
        
        return ValidationResult.success();
    }

    @Override
    public String getName() {
        return "ContinuityValidator";
    }
}
