package com.example.course_select_check.validator;

import com.example.course_select_check.model.UserSelection;
import com.example.course_select_check.model.ValidationRule;
import com.example.course_select_check.model.ValidationResult;

/**
 * 课程选择校验器接口
 */
public interface CourseValidator {
    
    /**
     * 执行校验
     * @param selection 用户选择
     * @param rule 校验规则
     * @return 校验结果
     */
    ValidationResult validate(UserSelection selection, ValidationRule rule);
    
    /**
     * 获取校验器名称
     */
    String getName();
}
