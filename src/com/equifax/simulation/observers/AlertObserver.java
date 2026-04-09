package com.equifax.simulation.observers;

import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class AlertObserver {
    private final List<Map<String, Object>> alerts = new ArrayList<>();

    public void onEvent(Map<String, Object> payload) {
        Map<String, Object> alert = new LinkedHashMap<>();
        alert.put("at", Instant.now().toString());
        alert.putAll(payload);
        alerts.add(alert);
        System.out.println(
                "[ALERT] "
                        + alert.get("severity")
                        + " | "
                        + alert.get("reason")
                        + " | requestId="
                        + alert.get("requestId")
        );
    }

    public List<Map<String, Object>> all() {
        return new ArrayList<>(alerts);
    }
}

