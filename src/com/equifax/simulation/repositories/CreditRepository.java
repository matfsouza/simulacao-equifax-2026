package com.equifax.simulation.repositories;

import com.equifax.simulation.models.CreditScore;
import java.util.Optional;

public interface CreditRepository {
    Optional<CreditScore> findByDocument(String documentToken);
}

