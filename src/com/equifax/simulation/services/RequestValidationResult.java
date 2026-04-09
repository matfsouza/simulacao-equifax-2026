package com.equifax.simulation.services;

public class RequestValidationResult {
    private final boolean ok;
    private final String reason;

    private RequestValidationResult(boolean ok, String reason) {
        this.ok = ok;
        this.reason = reason;
    }

    public static RequestValidationResult success() {
        return new RequestValidationResult(true, null);
    }

    public static RequestValidationResult failure(String reason) {
        return new RequestValidationResult(false, reason);
    }

    public boolean isOk() {
        return ok;
    }

    public String getReason() {
        return reason;
    }
}

