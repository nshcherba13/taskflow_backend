package com.taskflow.taskservice.dto;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TaskRequestValidationTest {

    private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

    @Test
    void shouldFailValidationWhenCreateTaskRequestIsMissingRequiredFields() {
        CreateTaskRequest request = new CreateTaskRequest(" ", null, null);

        Set<ConstraintViolation<CreateTaskRequest>> violations = validator.validate(request);

        assertEquals(2, violations.size());
        assertTrue(violations.stream().anyMatch(violation -> violation.getPropertyPath().toString().equals("title")));
        assertTrue(violations.stream().anyMatch(violation -> violation.getPropertyPath().toString().equals("userId")));
    }

    @Test
    void shouldFailValidationWhenUpdateTaskStatusRequestHasNullStatus() {
        UpdateTaskStatusRequest request = new UpdateTaskStatusRequest(null);

        Set<ConstraintViolation<UpdateTaskStatusRequest>> violations = validator.validate(request);

        assertEquals(1, violations.size());
        assertTrue(violations.stream().anyMatch(violation -> violation.getPropertyPath().toString().equals("status")));
    }

    @Test
    void shouldFailValidationWhenCreateCommentRequestHasBlankContent() {
        CreateCommentRequest request = new CreateCommentRequest(" ");

        Set<ConstraintViolation<CreateCommentRequest>> violations = validator.validate(request);

        assertEquals(1, violations.size());
        assertTrue(violations.stream().anyMatch(violation -> violation.getPropertyPath().toString().equals("content")));
    }

    @Test
    void shouldFailValidationWhenAddTagRequestHasBlankName() {
        AddTagRequest request = new AddTagRequest(" ");

        Set<ConstraintViolation<AddTagRequest>> violations = validator.validate(request);

        assertEquals(1, violations.size());
        assertTrue(violations.stream().anyMatch(violation -> violation.getPropertyPath().toString().equals("name")));
    }
}
