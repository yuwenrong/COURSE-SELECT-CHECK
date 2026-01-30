package com.example.course_select_check.config;

import com.example.course_select_check.service.CourseSelectionValidationService;
import com.example.course_select_check.service.CourseSelectionValidationServiceImpl;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 校验配置类
 */
@Configuration
public class ValidationConfig {
    
    @Bean
    public CourseSelectionValidationService courseSelectionValidationService() {
        return new CourseSelectionValidationServiceImpl();
    }
}
