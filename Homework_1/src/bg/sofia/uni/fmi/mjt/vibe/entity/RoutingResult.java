package bg.sofia.uni.fmi.mjt.vibe.entity;

import java.util.List;

public record RoutingResult(Prompt prompt, Model chosenModel, 
    double score, List<Model> alternatives) {
    
    public RoutingResult {
        if (prompt == null) {
            throw new IllegalArgumentException("Prompt cannot be null");
        }

        if (chosenModel == null) {
            throw new IllegalArgumentException("The model that has been chosen cannot be null");
        }

        if (alternatives == null) {
            throw new IllegalArgumentException("Alterntaives cannot be null");
        }

        if (score < 0) {
            throw new IllegalArgumentException("Score cannot be negative");
        } 

        alternatives = List.copyOf(alternatives);
    }

}
