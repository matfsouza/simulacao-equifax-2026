package com.equifax.simulation.services;

import com.equifax.simulation.models.Principal;
import com.equifax.simulation.models.RequestContext;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

public class RequestValidator {
    private final List<Pattern> forbiddenPatterns;

    public RequestValidator(List<Pattern> forbiddenPatterns) {
        this.forbiddenPatterns = forbiddenPatterns;
    }

    public boolean isAuthorized(Principal principal, String endpoint) {
        Map<String, Set<String>> accessMatrix = Map.of(
                "/credit-score", Set.of("client", "soc_analyst", "admin"),
                "/security/alerts", Set.of("soc_analyst", "admin"),
                "/security/policies", Set.of("admin")
        );
        Set<String> allowedRoles = accessMatrix.getOrDefault(endpoint, Set.of());
        return allowedRoles.contains(principal.getRole());
    }

    public RequestValidationResult validatePayload(RequestContext request) {
        String headersCorpus = String.join(" ", request.getHeaders().values());
        String payloadCorpus = request.getBody().toString();
        String corpus = headersCorpus + " " + payloadCorpus;

        for (Pattern pattern : forbiddenPatterns) {
            if (pattern.matcher(corpus).find()) {
                return RequestValidationResult.failure("Blocked by pattern: " + pattern);
            }
        }

        return RequestValidationResult.success();
    }
}

