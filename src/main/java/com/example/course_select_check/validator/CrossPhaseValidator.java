package com.example.course_select_check.validator;

import com.example.course_select_check.model.TimeSlot;
import com.example.course_select_check.model.UserSelection;
import com.example.course_select_check.model.ValidationRule;
import com.example.course_select_check.model.ValidationResult;

/**
 * 跨阶段校验器
 * 校验用户选择是否跨越多个阶段
 */
public class CrossPhaseValidator extends AbstractValidator {
    
    @Override
    public ValidationResult validate(UserSelection selection, ValidationRule rule) {
        // 如果允许跨阶段，直接通过
        if (rule.isAllowCrossPhase()) {
            return ValidationResult.success();
        }
        
        ValidationResult skipResult = skipIfEmpty(selection);
        if (skipResult != null) {
            return skipResult;
        }
        
        // 检查所有选择是否在同一阶段
        TimeSlot first = selection.getFirst();
        for (int i = 1; i < selection.size(); i++) {
            if (!first.isSamePhase(selection.get(i))) {
                return ValidationResult.failure("不允许跨阶段选择，所有时段必须在同一阶段内");
            }
        }
        
        return ValidationResult.success();
    }

    @Override
    public String getName() {
        return "CrossPhaseValidator";
    }
}
