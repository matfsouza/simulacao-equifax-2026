package com.equifax.simulation.core;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

public class EventBus {
    private final Map<String, List<Consumer<Map<String, Object>>>> listeners = new HashMap<>();

    public void subscribe(String eventName, Consumer<Map<String, Object>> listener) {
        listeners.computeIfAbsent(eventName, key -> new ArrayList<>()).add(listener);
    }

    public void publish(String eventName, Map<String, Object> payload) {
        List<Consumer<Map<String, Object>>> consumers = listeners.getOrDefault(eventName, List.of());
        for (Consumer<Map<String, Object>> consumer : consumers) {
            try {
                consumer.accept(payload);
            } catch (Exception error) {
                System.err.println("[event-bus] listener error: " + error.getMessage());
            }
        }
    }
}

