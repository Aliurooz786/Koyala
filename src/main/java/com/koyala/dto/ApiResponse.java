package com.koyala.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.koyala.common.context.CorrelationIdContext;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiResponse<T> {

    private boolean success;
    private T data;
    private MetaInfo meta;

    public static <T> ApiResponse<T> ok(T data) {
        return ApiResponse.<T>builder()
                .success(true)
                .data(data)
                .meta(currentMeta())
                .build();
    }

    public static MetaInfo currentMeta() {
        return MetaInfo.builder()
                .correlationId(CorrelationIdContext.get())
                .timestamp(Instant.now())
                .build();
    }
}
