package com.example.course_select_check.validator;

import com.example.course_select_check.model.Quarter;
import com.example.course_select_check.model.TimeSlot;
import com.example.course_select_check.model.UserSelection;
import com.example.course_select_check.model.ValidationRule;
import com.example.course_select_check.model.ValidationResult;

import java.util.Set;

/**
 * 结尾时段校验器
 * 校验最后一个选择的时段是否允许作为结尾
 */
public class EndQuarterValidator extends AbstractValidator {
    
    @Override
    public ValidationResult validate(UserSelection selection, ValidationRule rule) {
        ValidationResult skipResult = skipIfEmpty(selection);
        if (skipResult != null) {
            return skipResult;
        }
        
        Set<Quarter> forbiddenEnds = rule.getForbiddenEndQuarters();
        if (forbiddenEnds.isEmpty()) {
            return ValidationResult.success();
        }
        
        TimeSlot lastSlot = selection.getLast();
        Quarter lastQuarter = lastSlot.getQuarter();
        
        if (forbiddenEnds.contains(lastQuarter)) {
            return ValidationResult.failure(
                String.format("'%s'不允许作为选择的结尾时段", lastQuarter.getName())
            );
        }
        
        return ValidationResult.success();
    }

    @Override
    public String getName() {
        return "EndQuarterValidator";
    }
}
