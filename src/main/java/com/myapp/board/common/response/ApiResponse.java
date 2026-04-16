package com.myapp.board.common.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiResponse<T> {

    private final int statusCode;
    private final String businessCode;
    private final String message;
    private final T data;

    public static <T> ApiResponse<T> success(T data) {
        return ApiResponse.<T>builder()
                .statusCode(BusinessErrorCode.SUCCESS.getHttpStatus())
                .businessCode(BusinessErrorCode.SUCCESS.getCode())
                .message(BusinessErrorCode.SUCCESS.getMessage())
                .data(data)
                .build();
    }

    public static <T> ApiResponse<T> created(T data) {
        return ApiResponse.<T>builder()
                .statusCode(BusinessErrorCode.CREATED.getHttpStatus())
                .businessCode(BusinessErrorCode.CREATED.getCode())
                .message(BusinessErrorCode.CREATED.getMessage())
                .data(data)
                .build();
    }

    public static <T> ApiResponse<T> success() {
        return ApiResponse.<T>builder()
                .statusCode(BusinessErrorCode.SUCCESS.getHttpStatus())
                .businessCode(BusinessErrorCode.SUCCESS.getCode())
                .message(BusinessErrorCode.SUCCESS.getMessage())
                .build();
    }

    public static <T> ApiResponse<T> error(BusinessErrorCode errorCode) {
        return ApiResponse.<T>builder()
                .statusCode(errorCode.getHttpStatus())
                .businessCode(errorCode.getCode())
                .message(errorCode.getMessage())
                .build();
    }

    public static <T> ApiResponse<T> error(BusinessErrorCode errorCode, String message) {
        return ApiResponse.<T>builder()
                .statusCode(errorCode.getHttpStatus())
                .businessCode(errorCode.getCode())
                .message(message)
                .build();
    }
}
