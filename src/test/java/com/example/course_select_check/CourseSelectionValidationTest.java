package com.example.course_select_check;

import com.example.course_select_check.model.*;
import com.example.course_select_check.service.CourseSelectionValidationService;
import com.example.course_select_check.service.CourseSelectionValidationServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 课程选择校验测试类
 */
public class CourseSelectionValidationTest {
    
    private CourseSelectionValidationService validationService;
    
    @BeforeEach
    void setUp() {
        validationService = new CourseSelectionValidationServiceImpl();
    }
    
    // ==================== 连续性校验测试 ====================
    
    @Test
    void testContinuity_Success() {
        // C1: 暑 -> 秋上 -> 秋下 连续选择
        UserSelection selection = new UserSelection(List.of(
            new TimeSlot(Phase.C1, Quarter.SUMMER),
            new TimeSlot(Phase.C1, Quarter.AUTUMN_FIRST),
            new TimeSlot(Phase.C1, Quarter.AUTUMN_SECOND)
        ));
        
        ValidationRule rule = ValidationRule.builder()
            .forbidSkipSelection(true)
            .build();
        
        ValidationResult result = validationService.validate(selection, rule);
        assertTrue(result.isValid(), "连续选择应该通过校验");
    }
    
    @Test
    void testContinuity_Fail_Skip() {
        // C1: 暑 -> 秋下 跳着选
        UserSelection selection = new UserSelection(List.of(
            new TimeSlot(Phase.C1, Quarter.SUMMER),
            new TimeSlot(Phase.C1, Quarter.AUTUMN_SECOND)
        ));
        
        ValidationRule rule = ValidationRule.builder()
            .forbidSkipSelection(true)
            .build();
        
        ValidationResult result = validationService.validate(selection, rule);
        assertFalse(result.isValid(), "跳着选择应该失败");
        assertTrue(result.getErrors().get(0).contains("连续"));
    }
    
    @Test
    void testContinuity_AllowSkip() {
        // 允许跳着选
        UserSelection selection = new UserSelection(List.of(
            new TimeSlot(Phase.C1, Quarter.SUMMER),
            new TimeSlot(Phase.C1, Quarter.AUTUMN_SECOND)
        ));
        
        ValidationRule rule = ValidationRule.builder()
            .forbidSkipSelection(false)
            .build();
        
        ValidationResult result = validationService.validate(selection, rule);
        assertTrue(result.isValid(), "允许跳着选时应该通过");
    }
    
    // ==================== 数量限制校验测试 ====================
    
    @Test
    void testCountLimit_Success() {
        UserSelection selection = new UserSelection(List.of(
            new TimeSlot(Phase.C1, Quarter.SUMMER),
            new TimeSlot(Phase.C1, Quarter.AUTUMN_FIRST)
        ));
        
        ValidationRule rule = ValidationRule.builder()
            .maxSelectionCount(3)
            .build();
        
        ValidationResult result = validationService.validate(selection, rule);
        assertTrue(result.isValid(), "数量在限制内应该通过");
    }
    
    @Test
    void testCountLimit_Fail() {
        UserSelection selection = new UserSelection(List.of(
            new TimeSlot(Phase.C1, Quarter.SUMMER),
            new TimeSlot(Phase.C1, Quarter.AUTUMN_FIRST),
            new TimeSlot(Phase.C1, Quarter.AUTUMN_SECOND)
        ));
        
        ValidationRule rule = ValidationRule.builder()
            .maxSelectionCount(2)
            .build();
        
        ValidationResult result = validationService.validate(selection, rule);
        assertFalse(result.isValid(), "数量超过限制应该失败");
        assertTrue(result.getErrors().get(0).contains("超过最大"));
    }
    
    // ==================== 跨阶段校验测试 ====================
    
    @Test
    void testCrossPhase_NotAllowed_Fail() {
        // C1 暑 -> C2 秋上 跨阶段
        UserSelection selection = new UserSelection(List.of(
            new TimeSlot(Phase.C1, Quarter.SUMMER),
            new TimeSlot(Phase.C2, Quarter.AUTUMN_FIRST)
        ));
        
        ValidationRule rule = ValidationRule.builder()
            .allowCrossPhase(false)
            .forbidSkipSelection(false)  // 不校验连续性
            .build();
        
        ValidationResult result = validationService.validate(selection, rule);
        assertFalse(result.isValid(), "不允许跨阶段时应该失败");
        assertTrue(result.getErrors().get(0).contains("跨阶段"));
    }
    
    @Test
    void testCrossPhase_Allowed_Success() {
        UserSelection selection = new UserSelection(List.of(
            new TimeSlot(Phase.C1, Quarter.SUMMER),
            new TimeSlot(Phase.C2, Quarter.AUTUMN_FIRST)
        ));
        
        ValidationRule rule = ValidationRule.builder()
            .allowCrossPhase(true)
            .forbidSkipSelection(false)
            .build();
        
        ValidationResult result = validationService.validate(selection, rule);
        assertTrue(result.isValid(), "允许跨阶段时应该通过");
    }
    
    // ==================== 单独节点选择校验测试 ====================
    
    @Test
    void testStandalone_Allowed_Success() {
        // 只允许 暑 单独选择
        UserSelection selection = new UserSelection(List.of(
            new TimeSlot(Phase.C1, Quarter.SUMMER)
        ));
        
        ValidationRule rule = ValidationRule.builder()
            .standaloneAllowedQuarters(Set.of(Quarter.SUMMER))
            .build();
        
        ValidationResult result = validationService.validate(selection, rule);
        assertTrue(result.isValid(), "允许单独选择的季度应该通过");
    }
    
    @Test
    void testStandalone_NotAllowed_Fail() {
        // 秋上 不允许单独选择
        UserSelection selection = new UserSelection(List.of(
            new TimeSlot(Phase.C1, Quarter.AUTUMN_FIRST)
        ));
        
        ValidationRule rule = ValidationRule.builder()
            .standaloneAllowedQuarters(Set.of(Quarter.SUMMER))
            .build();
        
        ValidationResult result = validationService.validate(selection, rule);
        assertFalse(result.isValid(), "不允许单独选择的季度应该失败");
        assertTrue(result.getErrors().get(0).contains("不允许单独选择"));
    }
    
    @Test
    void testStandalone_MultipleSelection_Ignore() {
        // 选择多个时，单独选择规则不生效
        UserSelection selection = new UserSelection(List.of(
            new TimeSlot(Phase.C1, Quarter.AUTUMN_FIRST),
            new TimeSlot(Phase.C1, Quarter.AUTUMN_SECOND)
        ));
        
        ValidationRule rule = ValidationRule.builder()
            .standaloneAllowedQuarters(Set.of(Quarter.SUMMER))
            .build();
        
        ValidationResult result = validationService.validate(selection, rule);
        assertTrue(result.isValid(), "选择多个时，单独选择校验应忽略");
    }
    
    // ==================== 结尾校验测试 ====================
    
    @Test
    void testEndQuarter_Forbidden_Fail() {
        // 春上 不允许作为结尾，选择连续的时段到春上
        UserSelection selection = new UserSelection(List.of(
            new TimeSlot(Phase.C1, Quarter.SUMMER),
            new TimeSlot(Phase.C1, Quarter.AUTUMN_FIRST),
            new TimeSlot(Phase.C1, Quarter.AUTUMN_SECOND),
            new TimeSlot(Phase.C1, Quarter.WINTER),
            new TimeSlot(Phase.C1, Quarter.SPRING_FIRST)
        ));
        
        ValidationRule rule = ValidationRule.builder()
            .forbiddenEndQuarters(Set.of(Quarter.SPRING_FIRST))
            .build();
        
        ValidationResult result = validationService.validate(selection, rule);
        assertFalse(result.isValid(), "不允许作为结尾的季度应该失败");
        assertTrue(result.getErrors().get(0).contains("不允许作为选择的结尾"));
    }
    
    @Test
    void testEndQuarter_Allowed_Success() {
        UserSelection selection = new UserSelection(List.of(
            new TimeSlot(Phase.C1, Quarter.SUMMER),
            new TimeSlot(Phase.C1, Quarter.AUTUMN_FIRST),
            new TimeSlot(Phase.C1, Quarter.AUTUMN_SECOND)
        ));
        
        ValidationRule rule = ValidationRule.builder()
            .forbiddenEndQuarters(Set.of(Quarter.SPRING_FIRST))
            .build();
        
        ValidationResult result = validationService.validate(selection, rule);
        assertTrue(result.isValid(), "允许作为结尾的季度应该通过");
    }
    
    // ==================== 综合场景测试 ====================
    
    @Test
    void testComplexScenario_Success() {
        // C1: 暑 -> 秋上 -> 秋下 连续3个
        UserSelection selection = new UserSelection(List.of(
            new TimeSlot(Phase.C1, Quarter.SUMMER),
            new TimeSlot(Phase.C1, Quarter.AUTUMN_FIRST),
            new TimeSlot(Phase.C1, Quarter.AUTUMN_SECOND)
        ));
        
        ValidationRule rule = ValidationRule.builder()
            .forbidSkipSelection(true)
            .maxSelectionCount(5)
            .allowCrossPhase(false)
            .forbiddenEndQuarters(Set.of(Quarter.SPRING_FIRST))
            .build();
        
        ValidationResult result = validationService.validate(selection, rule);
        assertTrue(result.isValid(), "综合场景应该通过");
    }
    
    @Test
    void testComplexScenario_MultipleErrors() {
        // 跨阶段 + 超过数量限制
        UserSelection selection = new UserSelection(List.of(
            new TimeSlot(Phase.C1, Quarter.SUMMER),
            new TimeSlot(Phase.C2, Quarter.AUTUMN_FIRST),
            new TimeSlot(Phase.C2, Quarter.AUTUMN_SECOND)
        ));
        
        ValidationRule rule = ValidationRule.builder()
            .maxSelectionCount(2)
            .allowCrossPhase(false)
            .forbidSkipSelection(false)
            .build();
        
        ValidationResult result = validationService.validate(selection, rule);
        assertFalse(result.isValid());
        assertEquals(2, result.getErrors().size(), "应该返回两个错误");
    }
    
    @Test
    void testEmptySelection() {
        UserSelection selection = new UserSelection(List.of());
        
        ValidationRule rule = ValidationRule.builder()
            .forbidSkipSelection(true)
            .maxSelectionCount(3)
            .build();
        
        ValidationResult result = validationService.validate(selection, rule);
        assertTrue(result.isValid(), "空选择应该通过校验");
    }
    
    // ==================== 快速失败模式测试 ====================
    
    @Test
    void testFailFast_TerminateOnFirstError() {
        // 同时违反数量限制和跨阶段规则
        UserSelection selection = new UserSelection(List.of(
            new TimeSlot(Phase.C1, Quarter.SUMMER),
            new TimeSlot(Phase.C2, Quarter.AUTUMN_FIRST),
            new TimeSlot(Phase.C2, Quarter.AUTUMN_SECOND)
        ));
        
        ValidationRule rule = ValidationRule.builder()
            .maxSelectionCount(2)              // 超过数量限制
            .allowCrossPhase(false)            // 不允许跨阶段
            .forbidSkipSelection(false)
            .failFast(true)                    // 启用快速失败
            .build();
        
        ValidationResult result = validationService.validate(selection, rule);
        assertFalse(result.isValid(), "应该失败");
        assertEquals(1, result.getErrors().size(), "快速失败模式应该只返回第一个错误");
    }
    
    @Test
    void testNonFailFast_CollectAllErrors() {
        // 同时违反数量限制和跨阶段规则
        UserSelection selection = new UserSelection(List.of(
            new TimeSlot(Phase.C1, Quarter.SUMMER),
            new TimeSlot(Phase.C2, Quarter.AUTUMN_FIRST),
            new TimeSlot(Phase.C2, Quarter.AUTUMN_SECOND)
        ));
        
        ValidationRule rule = ValidationRule.builder()
            .maxSelectionCount(2)              // 超过数量限制
            .allowCrossPhase(false)            // 不允许跨阶段
            .forbidSkipSelection(false)
            .failFast(false)                   // 非快速失败模式
            .build();
        
        ValidationResult result = validationService.validate(selection, rule);
        assertFalse(result.isValid(), "应该失败");
        assertEquals(2, result.getErrors().size(), "非快速失败模式应该收集所有错误");
    }
}
