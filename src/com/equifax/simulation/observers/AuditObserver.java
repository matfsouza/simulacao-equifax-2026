package com.equifax.simulation.observers;

import com.equifax.simulation.core.AuditLogSingleton;
import java.util.Map;

public class AuditObserver {
    private final AuditLogSingleton auditLog;

    public AuditObserver(AuditLogSingleton auditLog) {
        this.auditLog = auditLog;
    }

    public void onEvent(Map<String, Object> payload) {
        auditLog.append(payload);
    }
}

