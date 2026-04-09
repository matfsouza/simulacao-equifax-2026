package com.equifax.simulation.models;

public class Principal {
    private final String userId;
    private final String role;
    private final String status;

    public Principal(String userId, String role, String status) {
        this.userId = userId;
        this.role = role;
        this.status = status;
    }

    public String getUserId() {
        return userId;
    }

    public String getRole() {
        return role;
    }

    public String getStatus() {
        return status;
    }
}

