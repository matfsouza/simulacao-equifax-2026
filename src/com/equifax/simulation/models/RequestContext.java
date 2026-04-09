package com.equifax.simulation.models;

import java.util.Collections;
import java.util.Map;

public class RequestContext {
    private final String token;
    private final String ip;
    private final String endpoint;
    private final Map<String, String> headers;
    private final Map<String, Object> body;

    public RequestContext(
            String token,
            String ip,
            String endpoint,
            Map<String, String> headers,
            Map<String, Object> body
    ) {
        this.token = token;
        this.ip = ip;
        this.endpoint = endpoint;
        this.headers = headers == null ? Collections.emptyMap() : Collections.unmodifiableMap(headers);
        this.body = body == null ? Collections.emptyMap() : Collections.unmodifiableMap(body);
    }

    public String getToken() {
        return token;
    }

    public String getIp() {
        return ip;
    }

    public String getEndpoint() {
        return endpoint;
    }

    public Map<String, String> getHeaders() {
        return headers;
    }

    public Map<String, Object> getBody() {
        return body;
    }
}

