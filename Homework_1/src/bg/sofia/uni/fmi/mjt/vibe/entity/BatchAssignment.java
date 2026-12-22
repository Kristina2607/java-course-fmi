package bg.sofia.uni.fmi.mjt.vibe.entity;

import java.util.Map;
import java.util.List;

public record BatchAssignment(Map<String, String> promptToModel, 
    List<String> unassignedPromptIds, double totalScore) {
    
    public BatchAssignment {
        if (promptToModel == null || unassignedPromptIds == null) {
            throw new IllegalArgumentException("Collections cannot be null");
        }
        if (totalScore < 0) {
            throw new IllegalArgumentException("Total score cannot be negative");
        } 

        promptToModel = Map.copyOf(promptToModel);
        unassignedPromptIds = List.copyOf(unassignedPromptIds);
    }
}
