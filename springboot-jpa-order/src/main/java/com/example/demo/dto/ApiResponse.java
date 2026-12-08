package com.example.demo.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

// 統一回傳格式
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ApiResponse<T> {

    private String message;
    private T data;

    // 成功回應
    public static <T> ApiResponse<T> success(String message, T data) {
        return new ApiResponse<T>(message, data);
    }

    // 失敗回應
    public static <T> ApiResponse<T> error(String message) {
        return new ApiResponse<T>(message, null);
    }
}