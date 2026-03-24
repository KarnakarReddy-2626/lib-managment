package com.library.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ApiResponse {
    private String message;
    private Object data;
    private Boolean success;
    private Integer statusCode;

    public ApiResponse(String message, Boolean success) {
        this.message = message;
        this.success = success;
        this.statusCode = success ? 200 : 400;
    }

    public ApiResponse(String message, Object data, Boolean success) {
        this.message = message;
        this.data = data;
        this.success = success;
        this.statusCode = success ? 200 : 400;
    }
}
