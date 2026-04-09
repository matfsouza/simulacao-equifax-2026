package com.equifax.simulation.core.strategies;

public interface ExfiltrationStrategy {
    long windowMs();
    long maxBytes();
}

