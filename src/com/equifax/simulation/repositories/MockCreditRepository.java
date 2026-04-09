package com.equifax.simulation.repositories;

import com.equifax.simulation.models.CreditScore;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class MockCreditRepository implements CreditRepository {
    private final Map<String, CreditScore> mockData = new HashMap<>();

    public MockCreditRepository() {
        mockData.put("doc_tok_001", new CreditScore("doc_tok_001", 742, "LOW", "MockBureau-A"));
        mockData.put("doc_tok_002", new CreditScore("doc_tok_002", 588, "MEDIUM", "MockBureau-A"));
        mockData.put("doc_tok_003", new CreditScore("doc_tok_003", 421, "HIGH", "MockBureau-A"));
    }

    @Override
    public Optional<CreditScore> findByDocument(String documentToken) {
        return Optional.ofNullable(mockData.get(documentToken));
    }
}

