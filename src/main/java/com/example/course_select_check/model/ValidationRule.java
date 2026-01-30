package com.example.course_select_check.model;

import java.util.Set;

/**
 * 校验规则配置 - 从Apollo或其他配置中心获取
 */
public class ValidationRule {
    
    // 是否禁止跳着选（不连续选择）
    private boolean forbidSkipSelection = true;
    
    // 时段组合允许的最大数量
    private int maxSelectionCount = Integer.MAX_VALUE;
    
    // 是否允许跨阶段选择
    private boolean allowCrossPhase = false;
    
    // 可以单独选择的节点（季度）
    private Set<Quarter> standaloneAllowedQuarters = Set.of();
    
    // 不允许作为结尾的节点（季度）
    private Set<Quarter> forbiddenEndQuarters = Set.of();
    
    // 是否快速失败：遇到第一个错误就终止
    private boolean failFast = false;

    public ValidationRule() {
    }

    public boolean isForbidSkipSelection() {
        return forbidSkipSelection;
    }

    public void setForbidSkipSelection(boolean forbidSkipSelection) {
        this.forbidSkipSelection = forbidSkipSelection;
    }

    public int getMaxSelectionCount() {
        return maxSelectionCount;
    }

    public void setMaxSelectionCount(int maxSelectionCount) {
        this.maxSelectionCount = maxSelectionCount;
    }

    public boolean isAllowCrossPhase() {
        return allowCrossPhase;
    }

    public void setAllowCrossPhase(boolean allowCrossPhase) {
        this.allowCrossPhase = allowCrossPhase;
    }

    public Set<Quarter> getStandaloneAllowedQuarters() {
        return standaloneAllowedQuarters;
    }

    public void setStandaloneAllowedQuarters(Set<Quarter> standaloneAllowedQuarters) {
        this.standaloneAllowedQuarters = standaloneAllowedQuarters;
    }

    public Set<Quarter> getForbiddenEndQuarters() {
        return forbiddenEndQuarters;
    }

    public void setForbiddenEndQuarters(Set<Quarter> forbiddenEndQuarters) {
        this.forbiddenEndQuarters = forbiddenEndQuarters;
    }

    public boolean isFailFast() {
        return failFast;
    }

    public void setFailFast(boolean failFast) {
        this.failFast = failFast;
    }

    // Builder模式
    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private final ValidationRule rule = new ValidationRule();

        public Builder forbidSkipSelection(boolean value) {
            rule.forbidSkipSelection = value;
            return this;
        }

        public Builder maxSelectionCount(int value) {
            rule.maxSelectionCount = value;
            return this;
        }

        public Builder allowCrossPhase(boolean value) {
            rule.allowCrossPhase = value;
            return this;
        }

        public Builder standaloneAllowedQuarters(Set<Quarter> value) {
            rule.standaloneAllowedQuarters = value;
            return this;
        }

        public Builder forbiddenEndQuarters(Set<Quarter> value) {
            rule.forbiddenEndQuarters = value;
            return this;
        }

        public Builder failFast(boolean value) {
            rule.failFast = value;
            return this;
        }

        public ValidationRule build() {
            return rule;
        }
    }
}
