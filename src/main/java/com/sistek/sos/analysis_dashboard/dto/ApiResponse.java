package com.sistek.sos.analysis_dashboard.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ApiResponse<T> {

    private boolean success;
    private T data;
    private String error;

    // Basarili REST cevaplari icin data alanini dolduran ortak cevap zarfi olusturur.
    public static <T> ApiResponse<T> success(T data) {
        return new ApiResponse<>(
                true,
                data,
                null
        );
    }

    // Hatali REST cevaplari icin yalnizca guvenli hata mesajini tasiyan ortak zarf olusturur.
    public static <T> ApiResponse<T> error(String errorMessage) {
        return new ApiResponse<>(
                false,
                null,
                errorMessage
        );
    }
}
