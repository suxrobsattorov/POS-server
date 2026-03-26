package com.pos.kassa.common;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

/**
 * Standard JSON envelope for all API responses.
 *
 * <p>Success: {@code {"success":true,"data":{...},"message":"OK","timestamp":"..."}}
 * <p>Error:   {@code {"success":false,"error":"SOME_CODE","message":"...","timestamp":"..."}}
 */
@Getter
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiResponse<T> {

    private final boolean success;
    private final T data;
    private final String message;
    private final String error;

    @Builder.Default
    private final LocalDateTime timestamp = LocalDateTime.now();

    /** Convenience factory — success response with data and default "OK" message. */
    public static <T> ApiResponse<T> ok(T data) {
        return ApiResponse.<T>builder()
                .success(true)
                .data(data)
                .message("OK")
                .build();
    }

    /** Convenience factory — success response with data and custom message. */
    public static <T> ApiResponse<T> ok(T data, String message) {
        return ApiResponse.<T>builder()
                .success(true)
                .data(data)
                .message(message)
                .build();
    }

    /** Convenience factory — success response with no data payload. */
    public static <T> ApiResponse<T> ok(String message) {
        return ApiResponse.<T>builder()
                .success(true)
                .message(message)
                .build();
    }

    /** Convenience factory — error response. */
    public static <T> ApiResponse<T> error(String errorCode, String message) {
        return ApiResponse.<T>builder()
                .success(false)
                .error(errorCode)
                .message(message)
                .build();
    }
}
