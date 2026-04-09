package com.equifax.simulation.core.strategies;

public class StandardLimitStrategy implements ExfiltrationStrategy {
    @Override
    public long windowMs() {
        return 60_000L;
    }

    @Override
    public long maxBytes() {
        return 900L;
    }
}

