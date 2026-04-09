package com.equifax.simulation.models;

public class GatewayResponse {
    private final int status;
    private final Object data;

    public GatewayResponse(int status, Object data) {
        this.status = status;
        this.data = data;
    }

    public int getStatus() {
        return status;
    }

    public Object getData() {
        return data;
    }

    @Override
    public String toString() {
        return "GatewayResponse{"
                + "status=" + status
                + ", data=" + data
                + "}";
    }
}

