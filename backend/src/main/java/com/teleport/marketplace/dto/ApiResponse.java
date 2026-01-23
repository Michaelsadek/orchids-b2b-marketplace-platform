package com.teleport.marketplace.dto;

import java.util.List;
import java.util.Map;

public class ApiResponse<T> {
    private boolean success;
    private String message;
    private T data;
    private List<String> errors;
    private Map<String, String> validationErrors;

    public ApiResponse() {
    }

    public ApiResponse(boolean success, String message, T data, List<String> errors,
            Map<String, String> validationErrors) {
        this.success = success;
        this.message = message;
        this.data = data;
        this.errors = errors;
        this.validationErrors = validationErrors;
    }

    public boolean isSuccess() {
        return success;
    }

    public String getMessage() {
        return message;
    }

    public T getData() {
        return data;
    }

    public List<String> getErrors() {
        return errors;
    }

    public Map<String, String> getValidationErrors() {
        return validationErrors;
    }

    public static <T> ApiResponseBuilder<T> builder() {
        return new ApiResponseBuilder<>();
    }

    public static class ApiResponseBuilder<T> {
        private boolean success;
        private String message;
        private T data;
        private List<String> errors;
        private Map<String, String> validationErrors;

        public ApiResponseBuilder<T> success(boolean s) {
            this.success = s;
            return this;
        }

        public ApiResponseBuilder<T> message(String m) {
            this.message = m;
            return this;
        }

        public ApiResponseBuilder<T> data(T d) {
            this.data = d;
            return this;
        }

        public ApiResponseBuilder<T> errors(List<String> e) {
            this.errors = e;
            return this;
        }

        public ApiResponseBuilder<T> validationErrors(Map<String, String> v) {
            this.validationErrors = v;
            return this;
        }

        public ApiResponse<T> build() {
            return new ApiResponse<>(success, message, data, errors, validationErrors);
        }
    }

    public static <T> ApiResponse<T> success(T data) {
        return ApiResponse.<T>builder()
                .success(true)
                .data(data)
                .build();
    }

    public static <T> ApiResponse<T> success(String message, T data) {
        return ApiResponse.<T>builder()
                .success(true)
                .message(message)
                .data(data)
                .build();
    }

    public static <T> ApiResponse<T> success(String message) {
        return ApiResponse.<T>builder()
                .success(true)
                .message(message)
                .build();
    }

    public static <T> ApiResponse<T> error(String message) {
        return ApiResponse.<T>builder()
                .success(false)
                .message(message)
                .build();
    }

    public static <T> ApiResponse<T> error(String message, List<String> errors) {
        return ApiResponse.<T>builder()
                .success(false)
                .message(message)
                .errors(errors)
                .build();
    }

    public static <T> ApiResponse<T> error(String message, Map<String, String> validationErrors) {
        return ApiResponse.<T>builder()
                .success(false)
                .message(message)
                .validationErrors(validationErrors)
                .build();
    }

    public static <T> ApiResponse<T> error(String message, List<String> errors, Map<String, String> validationErrors) {
        return ApiResponse.<T>builder()
                .success(false)
                .message(message)
                .errors(errors)
                .validationErrors(validationErrors)
                .build();
    }
}
