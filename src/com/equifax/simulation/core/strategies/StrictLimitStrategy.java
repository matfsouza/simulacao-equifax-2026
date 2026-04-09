package com.equifax.simulation.core.strategies;

public class StrictLimitStrategy implements ExfiltrationStrategy {
    @Override
    public long windowMs() {
        return 60_000L;
    }

    @Override
    public long maxBytes() {
        return 220L;
    }
}

