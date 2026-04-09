package com.equifax.simulation.gateway;

import com.equifax.simulation.core.CircuitBreakerOpenException;
import com.equifax.simulation.core.EventBus;
import com.equifax.simulation.core.SecurityPolicyFactory;
import com.equifax.simulation.core.strategies.ExfiltrationStrategy;
import com.equifax.simulation.models.CreditScore;
import com.equifax.simulation.models.GatewayResponse;
import com.equifax.simulation.models.Principal;
import com.equifax.simulation.models.RequestContext;
import com.equifax.simulation.services.AuthService;
import com.equifax.simulation.services.CreditScoreService;
import com.equifax.simulation.services.RequestValidationResult;
import com.equifax.simulation.services.RequestValidator;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

public class ApiGatewayProxy {
    private final AuthService authService;
    private final RequestValidator validator;
    private final CreditScoreService scoreService;
    private final EventBus eventBus;

    private final Map<String, TransferWindow> transferRegistry = new LinkedHashMap<>();
    private final Map<String, BlockEntry> blockRegistry = new LinkedHashMap<>();

    public ApiGatewayProxy(
            AuthService authService,
            RequestValidator validator,
            CreditScoreService scoreService,
            EventBus eventBus
    ) {
        this.authService = authService;
        this.validator = validator;
        this.scoreService = scoreService;
        this.eventBus = eventBus;
    }

    public GatewayResponse handleRequest(RequestContext request) {
        String requestId = "req-" + UUID.randomUUID().toString().substring(0, 7);
        long now = System.currentTimeMillis();

        publishAudit("request.received", Map.of(
                "requestId", requestId,
                "endpoint", request.getEndpoint(),
                "ip", request.getIp()
        ));

        Optional<Principal> principalOpt = authService.validateToken(request.getToken());
        if (principalOpt.isEmpty()) {
            publishAudit("request.denied", Map.of(
                    "requestId", requestId,
                    "reason", "invalid_token",
                    "ip", request.getIp()
            ));
            return new GatewayResponse(401, Map.of("error", "Unauthorized."));
        }

        Principal principal = principalOpt.get();

        if (isBlocked(principal.getUserId(), request.getIp(), now)) {
            publishAudit("request.denied", Map.of(
                    "requestId", requestId,
                    "reason", "principal_blocked",
                    "userId", principal.getUserId(),
                    "ip", request.getIp()
            ));
            return new GatewayResponse(423, Map.of("error", "Principal blocked by security policy."));
        }

        if (!validator.isAuthorized(principal, request.getEndpoint())) {
            publishAudit("request.denied", Map.of(
                    "requestId", requestId,
                    "reason", "not_authorized",
                    "userId", principal.getUserId()
            ));
            return new GatewayResponse(403, Map.of("error", "Forbidden."));
        }

        RequestValidationResult validation = validator.validatePayload(request);
        if (!validation.isOk()) {
            blockPrincipal(principal.getUserId(), request.getIp(), "malicious_payload", now);
            publishAlert(Map.of(
                    "requestId", requestId,
                    "severity", "CRITICAL",
                    "reason", validation.getReason(),
                    "userId", principal.getUserId(),
                    "ip", request.getIp()
            ));
            publishAudit("request.denied", Map.of(
                    "requestId", requestId,
                    "reason", "payload_blocked",
                    "details", validation.getReason()
            ));
            return new GatewayResponse(403, Map.of("error", "Malicious request blocked."));
        }

        try {
            boolean simulateDependencyFailure = toBoolean(request.getBody().get("simulateDependencyFailure"));
            String documentToken = String.valueOf(request.getBody().get("documentToken"));
            Optional<CreditScore> scoreOpt = scoreService.getCreditScore(documentToken, simulateDependencyFailure);

            if (scoreOpt.isEmpty()) {
                publishAudit("request.completed", Map.of(
                        "requestId", requestId,
                        "status", 404,
                        "reason", "document_not_found",
                        "userId", principal.getUserId()
                ));
                return new GatewayResponse(404, Map.of("error", "Document not found."));
            }

            CreditScore score = scoreOpt.get();
            int dataSize = score.toString().getBytes(StandardCharsets.UTF_8).length;
            boolean exfiltrationBlocked = registerAndCheckExfiltration(
                    principal.getUserId(),
                    principal.getRole(),
                    request.getIp(),
                    dataSize,
                    now
            );

            if (exfiltrationBlocked) {
                blockPrincipal(principal.getUserId(), request.getIp(), "exfiltration_limit_exceeded", now);
                publishAlert(Map.of(
                        "requestId", requestId,
                        "severity", "CRITICAL",
                        "reason", "Exfiltration threshold exceeded.",
                        "userId", principal.getUserId(),
                        "ip", request.getIp()
                ));
                publishAudit("request.denied", Map.of(
                        "requestId", requestId,
                        "reason", "exfiltration_limit_exceeded",
                        "userId", principal.getUserId()
                ));
                return new GatewayResponse(429, Map.of("error", "Exfiltration limit exceeded."));
            }

            publishAudit("request.completed", Map.of(
                    "requestId", requestId,
                    "status", 200,
                    "userId", principal.getUserId(),
                    "transferredBytes", dataSize
            ));
            return new GatewayResponse(200, score.toMap());
        } catch (Exception error) {
            int status;
            String reason;
            if (error instanceof CircuitBreakerOpenException) {
                status = 503;
                reason = "circuit_breaker_open";
            } else {
                status = 502;
                reason = "dependency_failure";
            }

            publishAudit("request.failed", Map.of(
                    "requestId", requestId,
                    "userId", principal.getUserId(),
                    "reason", reason,
                    "details", error.getMessage()
            ));

            if (status == 502) {
                publishAlert(Map.of(
                        "requestId", requestId,
                        "severity", "HIGH",
                        "reason", "Dependency failure detected.",
                        "userId", principal.getUserId(),
                        "ip", request.getIp()
                ));
            }

            return new GatewayResponse(status, Map.of("error", error.getMessage()));
        }
    }

    private boolean registerAndCheckExfiltration(
            String userId,
            String role,
            String ip,
            int bytes,
            long now
    ) {
        ExfiltrationStrategy strategy = SecurityPolicyFactory.createExfiltrationStrategy(role);
        String key = userId + ":" + ip;
        TransferWindow existing = transferRegistry.get(key);

        if (existing == null || now - existing.windowStart > strategy.windowMs()) {
            transferRegistry.put(key, new TransferWindow(now, bytes));
            return false;
        }

        existing.totalBytes += bytes;
        return existing.totalBytes > strategy.maxBytes();
    }

    private void blockPrincipal(String userId, String ip, String reason, long now) {
        long blockUntil = now + (5 * 60_000L);
        blockRegistry.put(userId, new BlockEntry(reason, blockUntil));
        blockRegistry.put(ip, new BlockEntry(reason, blockUntil));
    }

    private boolean isBlocked(String userId, String ip, long now) {
        BlockEntry byUser = blockRegistry.get(userId);
        if (byUser != null && byUser.blockUntil > now) {
            return true;
        }
        BlockEntry byIp = blockRegistry.get(ip);
        return byIp != null && byIp.blockUntil > now;
    }

    private void publishAlert(Map<String, Object> payload) {
        eventBus.publish("security.alert", payload);
    }

    private void publishAudit(String type, Map<String, Object> payload) {
        Map<String, Object> fullPayload = new LinkedHashMap<>();
        fullPayload.put("type", type);
        fullPayload.putAll(payload);
        eventBus.publish("audit.event", fullPayload);
    }

    private boolean toBoolean(Object raw) {
        if (raw == null) {
            return false;
        }
        if (raw instanceof Boolean) {
            return (Boolean) raw;
        }
        return Boolean.parseBoolean(String.valueOf(raw));
    }

    private static class TransferWindow {
        private final long windowStart;
        private int totalBytes;

        private TransferWindow(long windowStart, int totalBytes) {
            this.windowStart = windowStart;
            this.totalBytes = totalBytes;
        }
    }

    private static class BlockEntry {
        private final String reason;
        private final long blockUntil;

        private BlockEntry(String reason, long blockUntil) {
            this.reason = reason;
            this.blockUntil = blockUntil;
        }
    }
}

