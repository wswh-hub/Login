package com.example.qqlogin.dto;

public class ApiResponse {
    private int code;
    private String message;
    private Object data;

    // 构造方法
    public ApiResponse() {}

    public ApiResponse(int code, String message, Object data) {
        this.code = code;
        this.message = message;
        this.data = data;
    }

    // 成功响应
    public static ApiResponse success(String message) {
        return new ApiResponse(200, message, null);
    }

    public static ApiResponse success(String message, Object data) {
        return new ApiResponse(200, message, data);
    }

    // 错误响应
    public static ApiResponse error(String message) {
        return new ApiResponse(400, message, null);
    }

    public static ApiResponse error(int code, String message) {
        return new ApiResponse(code, message, null);
    }

    // Getter和Setter
    public int getCode() { return code; }
    public void setCode(int code) { this.code = code; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public Object getData() { return data; }
    public void setData(Object data) { this.data = data; }
}