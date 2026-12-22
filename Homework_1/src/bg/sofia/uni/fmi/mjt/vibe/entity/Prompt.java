package bg.sofia.uni.fmi.mjt.vibe.entity;

import java.math.BigDecimal;
import java.util.Set;

public record Prompt(String id, Set<Capability> requiredCapabilities, 
    int estimatedTokens, BigDecimal maxCostPerKToken,
    int maxLatencyMillis) {
        
    public Prompt {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Id cannot be blank or null");
        }

        if (estimatedTokens <= 0) {
            throw new IllegalArgumentException("Estimated tokens shoud be positive");
        }

        if (requiredCapabilities == null || requiredCapabilities.isEmpty()) {
            throw new IllegalArgumentException("No required capabilities mentioned");
        }

        if (maxLatencyMillis < 0) {
            throw new IllegalArgumentException("Max latnecy millis cannot be negative");
        }

        if (maxCostPerKToken == null
                || maxCostPerKToken.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Invalid max cost per K token");
        }
        
        requiredCapabilities = Set.copyOf(requiredCapabilities);
    }
}
