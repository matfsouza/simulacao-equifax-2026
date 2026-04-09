package com.equifax.simulation.core;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class AuditLogSingleton {
    private static final AuditLogSingleton INSTANCE = new AuditLogSingleton();
    private final List<Map<String, Object>> entries = new ArrayList<>();

    private AuditLogSingleton() {
    }

    public static AuditLogSingleton getInstance() {
        return INSTANCE;
    }

    public synchronized Map<String, Object> append(Map<String, Object> entry) {
        Map<String, Object> immutable = new LinkedHashMap<>();
        immutable.put("seq", entries.size() + 1);
        immutable.put("timestamp", Instant.now().toString());
        immutable.putAll(entry);
        Map<String, Object> view = Collections.unmodifiableMap(immutable);
        entries.add(view);
        return view;
    }

    public synchronized List<Map<String, Object>> all() {
        return new ArrayList<>(entries);
    }
}

