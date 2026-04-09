package com.equifax.simulation.core;

import com.equifax.simulation.core.strategies.ExfiltrationStrategy;
import com.equifax.simulation.core.strategies.StandardLimitStrategy;
import com.equifax.simulation.core.strategies.StrictLimitStrategy;
import java.util.List;
import java.util.regex.Pattern;

public final class SecurityPolicyFactory {
    private SecurityPolicyFactory() {
    }

    public static List<Pattern> createPayloadRules() {
        return List.of(
                Pattern.compile("runtime\\.getruntime\\(\\)\\.exec", Pattern.CASE_INSENSITIVE),
                Pattern.compile("\\$\\{jndi:", Pattern.CASE_INSENSITIVE),
                Pattern.compile("<script>", Pattern.CASE_INSENSITIVE),
                Pattern.compile("\\bunion\\s+select\\b", Pattern.CASE_INSENSITIVE),
                Pattern.compile("\\.\\./\\.\\./", Pattern.CASE_INSENSITIVE)
        );
    }

    public static ExfiltrationStrategy createExfiltrationStrategy(String role) {
        if ("client".equals(role)) {
            return new StrictLimitStrategy();
        }
        return new StandardLimitStrategy();
    }
}

