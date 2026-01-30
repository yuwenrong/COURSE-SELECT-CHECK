package com.example.course_select_check.service;

import com.example.course_select_check.model.UserSelection;
import com.example.course_select_check.model.ValidationResult;
import com.example.course_select_check.model.ValidationRule;
import com.example.course_select_check.validator.*;

import java.util.ArrayList;
import java.util.List;

/**
 * 课程选择校验服务实现
 * 使用责任链模式组织多个校验器
 */
public class CourseSelectionValidationServiceImpl implements CourseSelectionValidationService {
    
    private final List<CourseValidator> validators;
    
    public CourseSelectionValidationServiceImpl() {
        // 按顺序注册所有校验器
        this.validators = new ArrayList<>();
        this.validators.add(new CountLimitValidator());      // 1. 先校验数量
        this.validators.add(new StandaloneValidator());      // 2. 校验单独选择
        this.validators.add(new CrossPhaseValidator());      // 3. 校验跨阶段
        this.validators.add(new ContinuityValidator());      // 4. 校验连续性
        this.validators.add(new EndQuarterValidator());      // 5. 校验结尾
    }
    
    /**
     * 支持自定义校验器顺序的构造函数（用于扩展）
     */
    public CourseSelectionValidationServiceImpl(List<CourseValidator> validators) {
        this.validators = new ArrayList<>(validators);
    }
    
    @Override
    public ValidationResult validate(UserSelection selection, ValidationRule rule) {
        List<String> allErrors = new ArrayList<>();
        boolean failFast = rule != null && rule.isFailFast();
        
        for (CourseValidator validator : validators) {
            ValidationResult result = validator.validate(selection, rule);
            if (!result.isValid()) {
                if (failFast) {
                    // 快速失败模式：立即返回第一个错误
                    return result;
                }
                allErrors.addAll(result.getErrors());
            }
        }
        
        if (allErrors.isEmpty()) {
            return ValidationResult.success();
        }
        return ValidationResult.failure(allErrors);
    }
    
    /**
     * 添加自定义校验器
     */
    public void addValidator(CourseValidator validator) {
        this.validators.add(validator);
    }
}
