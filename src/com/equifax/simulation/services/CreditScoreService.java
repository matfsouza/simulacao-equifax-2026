package com.equifax.simulation.services;

import com.equifax.simulation.core.CircuitBreaker;
import com.equifax.simulation.models.CreditScore;
import com.equifax.simulation.repositories.CreditRepository;
import java.util.Optional;

public class CreditScoreService {
    private final CreditRepository repository;
    private final CircuitBreaker breaker;

    public CreditScoreService(CreditRepository repository, CircuitBreaker breaker) {
        this.repository = repository;
        this.breaker = breaker;
    }

    public Optional<CreditScore> getCreditScore(String documentToken, boolean simulateDependencyFailure) throws Exception {
        return breaker.execute(() -> {
            if (simulateDependencyFailure) {
                throw new RuntimeException("Credit dependency unavailable.");
            }
            Thread.sleep(80L);
            return repository.findByDocument(documentToken);
        });
    }
}

