package com.koyala.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public enum ErrorCode {

    VALIDATION_ERROR(HttpStatus.BAD_REQUEST),
    BAD_REQUEST(HttpStatus.BAD_REQUEST),
    INVALID_REQUEST(HttpStatus.BAD_REQUEST),
    NOT_FOUND(HttpStatus.NOT_FOUND),
    UNAUTHORIZED(HttpStatus.UNAUTHORIZED),
    FORBIDDEN(HttpStatus.FORBIDDEN),
    INTERNAL_ERROR(HttpStatus.INTERNAL_SERVER_ERROR),
    INTERNAL_SERVER_ERROR(HttpStatus.INTERNAL_SERVER_ERROR),
    LLM_UNAVAILABLE(HttpStatus.SERVICE_UNAVAILABLE),
    AI_TIMEOUT(HttpStatus.GATEWAY_TIMEOUT),
    AI_RESPONSE_EMPTY(HttpStatus.BAD_GATEWAY),
    TEAM_NOT_FOUND(HttpStatus.NOT_FOUND),
    AGENT_NOT_FOUND(HttpStatus.NOT_FOUND),
    AGENT_LIMIT_EXCEEDED(HttpStatus.BAD_REQUEST),
    DISCUSSION_NOT_FOUND(HttpStatus.NOT_FOUND),
    DISCUSSION_INVALID_STATE(HttpStatus.CONFLICT),
    NO_ACTIVE_AGENTS(HttpStatus.BAD_REQUEST),
    NO_AGENT_RESPONSES(HttpStatus.BAD_REQUEST),
    PARTIAL_FAILURE(HttpStatus.OK),
    SUMMARY_GENERATION_FAILED(HttpStatus.INTERNAL_SERVER_ERROR),
    DOCUMENT_UNSUPPORTED_TYPE(HttpStatus.BAD_REQUEST),
    AGENT_EXECUTION_FAILED(HttpStatus.INTERNAL_SERVER_ERROR);

    private final HttpStatus defaultStatus;

    ErrorCode(HttpStatus defaultStatus) {
        this.defaultStatus = defaultStatus;
    }
}
