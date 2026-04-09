package com.equifax.simulation.core;

import java.util.concurrent.Callable;

public class CircuitBreaker {
    private enum State {
        CLOSED,
        OPEN,
        HALF_OPEN
    }

    private final int failureThreshold;
    private final long recoveryTimeoutMs;
    private int failureCount;
    private State state;
    private long openedAt;

    public CircuitBreaker(int failureThreshold, long recoveryTimeoutMs) {
        this.failureThreshold = failureThreshold;
        this.recoveryTimeoutMs = recoveryTimeoutMs;
        this.failureCount = 0;
        this.state = State.CLOSED;
        this.openedAt = 0L;
    }

    public synchronized <T> T execute(Callable<T> action) throws Exception {
        if (state == State.OPEN) {
            long elapsed = System.currentTimeMillis() - openedAt;
            if (elapsed < recoveryTimeoutMs) {
                throw new CircuitBreakerOpenException("Dependency temporarily isolated by circuit breaker.");
            }
            state = State.HALF_OPEN;
        }

        try {
            T result = action.call();
            onSuccess();
            return result;
        } catch (Exception error) {
            onFailure();
            throw error;
        }
    }

    private void onSuccess() {
        failureCount = 0;
        state = State.CLOSED;
        openedAt = 0L;
    }

    private void onFailure() {
        failureCount += 1;
        if (failureCount >= failureThreshold) {
            state = State.OPEN;
            openedAt = System.currentTimeMillis();
        }
    }
}

