package com.raynx.common.response;

public class SuccessResponse<T> {

    private String status;
    private String message;
    private T data;

    public SuccessResponse(String message, T data) {
        this.status = "success";
        this.message = message;
        this.data = data;
    }

    public static <T> SuccessResponse<T> of(String message, T data) {
        return new SuccessResponse<>(message, data);
    }

    public String getStatus() {
        return status;
    }

    public String getMessage() {
        return message;
    }

    public T getData() {
        return data;
    }
}