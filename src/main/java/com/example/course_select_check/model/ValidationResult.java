package com.example.course_select_check.model;

import java.util.ArrayList;
import java.util.List;

/**
 * 校验结果
 */
public class ValidationResult {
    private final boolean valid;
    private final List<String> errors;

    private ValidationResult(boolean valid, List<String> errors) {
        this.valid = valid;
        this.errors = errors;
    }

    public static ValidationResult success() {
        return new ValidationResult(true, List.of());
    }

    public static ValidationResult failure(String error) {
        return new ValidationResult(false, List.of(error));
    }

    public static ValidationResult failure(List<String> errors) {
        return new ValidationResult(false, errors);
    }

    public boolean isValid() {
        return valid;
    }

    public List<String> getErrors() {
        return errors;
    }

    public ValidationResult merge(ValidationResult other) {
        if (this.valid && other.valid) {
            return success();
        }
        List<String> mergedErrors = new ArrayList<>();
        mergedErrors.addAll(this.errors);
        mergedErrors.addAll(other.errors);
        return failure(mergedErrors);
    }
}
