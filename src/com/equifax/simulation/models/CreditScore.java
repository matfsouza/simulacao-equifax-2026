package com.equifax.simulation.models;

import java.util.LinkedHashMap;
import java.util.Map;

public class CreditScore {
    private final String documentToken;
    private final int score;
    private final String risk;
    private final String bureau;

    public CreditScore(String documentToken, int score, String risk, String bureau) {
        this.documentToken = documentToken;
        this.score = score;
        this.risk = risk;
        this.bureau = bureau;
    }

    public String getDocumentToken() {
        return documentToken;
    }

    public int getScore() {
        return score;
    }

    public String getRisk() {
        return risk;
    }

    public String getBureau() {
        return bureau;
    }

    public Map<String, Object> toMap() {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("documentToken", documentToken);
        result.put("score", score);
        result.put("risk", risk);
        result.put("bureau", bureau);
        return result;
    }

    @Override
    public String toString() {
        return toMap().toString();
    }
}

