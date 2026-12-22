package bg.sofia.uni.fmi.mjt.vibe.entity;

import java.math.BigDecimal;
import java.util.Set;

public record Model(String id, Set<Capability> capabilities, 
    BigDecimal costPerKToken, int latencyMillis,
    int contextWindowTokens, double qualityScore, int capacity) {

    @Override
    public int hashCode() {
        return id.hashCode();
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj)
            return true;
        if (obj == null)
            return false;
        if (getClass() != obj.getClass())
            return false;
        Model other = (Model) obj;
        return id.equals(other.id);
    }

    public Model {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Id cannot be blank or null");
        }

        if (contextWindowTokens <= 0) {
            throw new IllegalArgumentException("Context Window tokens shoud be positive");
        }

        if (capabilities == null || capabilities.isEmpty()) {
            throw new IllegalArgumentException("No capabilities available");
        }

        if (latencyMillis < 0) {
            throw new IllegalArgumentException("Latnecy Millis cannot be negative");
        }

        if (qualityScore < 0 || qualityScore > 1) {
            throw new IllegalArgumentException("Quality score should be between 0 and 1");
        }

        if (costPerKToken == null
                || costPerKToken.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Invalid cost per k token");
        }

        if (capacity < 1) {
            throw new IllegalArgumentException("Capacity should be positive");
        }

        capabilities = Set.copyOf(capabilities);
    }

    public boolean meetsResourceConstraints(Prompt prompt) {
        return contextWindowTokens >= prompt.estimatedTokens()
            && costPerKToken.compareTo(prompt.maxCostPerKToken()) <= 0
            && latencyMillis <= prompt.maxLatencyMillis();
    }

    public boolean isEligible(Prompt prompt) {
        return capabilities.containsAll(prompt.requiredCapabilities())
            && meetsResourceConstraints(prompt);
    }
}
