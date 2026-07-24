package com.koyala.unit.dto;

import com.koyala.dto.ExecuteAgentRequest;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class ExecuteAgentRequestValidationTest {

    private static ValidatorFactory factory;
    private static Validator validator;

    @BeforeAll
    static void setUpValidator() {
        factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @AfterAll
    static void tearDown() {
        factory.close();
    }

    @Test
    void validQuestion_passes() {
        ExecuteAgentRequest request = ExecuteAgentRequest.builder()
                .question("Should Koyala use PostgreSQL?")
                .build();

        Set<ConstraintViolation<ExecuteAgentRequest>> violations = validator.validate(request);

        assertThat(violations).isEmpty();
    }

    @Test
    void blankQuestion_fails() {
        ExecuteAgentRequest request = ExecuteAgentRequest.builder()
                .question("   ")
                .build();

        Set<ConstraintViolation<ExecuteAgentRequest>> violations = validator.validate(request);

        assertThat(violations).isNotEmpty();
    }

    @Test
    void shortQuestion_fails() {
        ExecuteAgentRequest request = ExecuteAgentRequest.builder()
                .question("Hi")
                .build();

        Set<ConstraintViolation<ExecuteAgentRequest>> violations = validator.validate(request);

        assertThat(violations).anyMatch(v -> v.getPropertyPath().toString().equals("question"));
    }

    @Test
    void tooLongQuestion_fails() {
        ExecuteAgentRequest request = ExecuteAgentRequest.builder()
                .question("x".repeat(5001))
                .build();

        Set<ConstraintViolation<ExecuteAgentRequest>> violations = validator.validate(request);

        assertThat(violations).anyMatch(v -> v.getPropertyPath().toString().equals("question"));
    }
}
