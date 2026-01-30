package com.example.course_select_check.validator;

import com.example.course_select_check.model.Quarter;
import com.example.course_select_check.model.TimeSlot;
import com.example.course_select_check.model.UserSelection;
import com.example.course_select_check.model.ValidationRule;
import com.example.course_select_check.model.ValidationResult;

/**
 * 单独节点选择校验器
 * 当用户只选择一个节点时，校验该节点是否允许单独选择
 */
public class StandaloneValidator extends AbstractValidator {
    
    @Override
    public ValidationResult validate(UserSelection selection, ValidationRule rule) {
        // 只有在只选一个时才进行此校验
        if (selection == null || selection.size() != 1) {
            return ValidationResult.success();
        }
        
        TimeSlot slot = selection.getFirst();
        Quarter quarter = slot.getQuarter();
        
        // 检查该季度是否允许单独选择
        if (!rule.getStandaloneAllowedQuarters().contains(quarter)) {
            return ValidationResult.failure(
                String.format("'%s'不允许单独选择，需要选择其他组合", quarter.getName())
            );
        }
        
        return ValidationResult.success();
    }

    @Override
    public String getName() {
        return "StandaloneValidator";
    }
}
