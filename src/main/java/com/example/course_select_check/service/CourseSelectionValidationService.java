package com.example.course_select_check.service;

import com.example.course_select_check.model.UserSelection;
import com.example.course_select_check.model.ValidationResult;
import com.example.course_select_check.model.ValidationRule;

/**
 * 课程选择校验服务接口
 */
public interface CourseSelectionValidationService {
    
    /**
     * 校验用户选择
     * @param selection 用户选择
     * @param rule 校验规则
     * @return 校验结果
     */
    ValidationResult validate(UserSelection selection, ValidationRule rule);
}
