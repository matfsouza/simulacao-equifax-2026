package com.equifax.simulation.services;

import com.equifax.simulation.models.Principal;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class AuthService {
    private final Map<String, Principal> tokens = new HashMap<>();

    public AuthService() {
        tokens.put("token-client-1", new Principal("u-client-1", "client", "ACTIVE"));
        tokens.put("token-soc-1", new Principal("u-soc-1", "soc_analyst", "ACTIVE"));
        tokens.put("token-admin-1", new Principal("u-admin-1", "admin", "ACTIVE"));
    }

    public Optional<Principal> validateToken(String token) {
        Principal principal = tokens.get(token);
        if (principal == null) {
            return Optional.empty();
        }
        if (!"ACTIVE".equals(principal.getStatus())) {
            return Optional.empty();
        }
        return Optional.of(principal);
    }
}

