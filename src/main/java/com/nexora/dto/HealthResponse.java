package com.nexora.dto;

public class HealthResponse {

    private String status;
    private String application;
    private String message;

    public HealthResponse(String status, String application, String message) {
        this.status = status;
        this.application = application;
        this.message = message;
    }

    public String getStatus() {
        return status;
    }

    public String getApplication() {
        return application;
    }

    public String getMessage() {
        return message;
    }
}