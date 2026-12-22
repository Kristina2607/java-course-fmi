package bg.sofia.uni.fmi.mjt.vibe.entity;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

public class BatchAssignmentTest {
    private static final double TOTAL_SCORE = 1.5;
    private static final Map<String, String> PROMPT_TO_MODEL = Map.of("Prompt1", "Model1", "Prompt2", "Model2");
    private static final List<String> UNASSIGNED_PROMPT_IDS = List.of("Prompt3");

    @Test
    void testConstructorWithNullPromptToModel() {
        assertThrows(IllegalArgumentException.class,
            () -> new BatchAssignment(null, UNASSIGNED_PROMPT_IDS, TOTAL_SCORE));
    }

    @Test 
    void tetstConstructorWithNullUnassignedPromptIds() {
        assertThrows(IllegalArgumentException.class,
            () -> new BatchAssignment(PROMPT_TO_MODEL, null, TOTAL_SCORE));
    }

    @Test 
    void testConstructorWithNegativeTotalScore() {
        assertThrows(IllegalArgumentException.class,
            () -> new BatchAssignment(PROMPT_TO_MODEL, UNASSIGNED_PROMPT_IDS, -1));
    }

    @Test 
    void testConstructorReturnsDefensiveCopyPromptToModel() {
        Map<String, String> original = new HashMap<>(PROMPT_TO_MODEL);
        BatchAssignment result = new BatchAssignment(original, UNASSIGNED_PROMPT_IDS, TOTAL_SCORE);

        original.clear();

        assertEquals(PROMPT_TO_MODEL, result.promptToModel());
    }

    @Test 
    void testConstructorReturnsDefensiveCopyUnassignedPromptIds() {
        List<String> original = new ArrayList<>(UNASSIGNED_PROMPT_IDS);
        BatchAssignment result = new BatchAssignment(PROMPT_TO_MODEL, original, TOTAL_SCORE);

        original.clear();

        assertEquals(UNASSIGNED_PROMPT_IDS, result.unassignedPromptIds());
    }

    @Test 
    void testConstructorAreUnmodifiablePromptToModel() {
        assertThrows(UnsupportedOperationException.class, 
            () -> new BatchAssignment(PROMPT_TO_MODEL, UNASSIGNED_PROMPT_IDS, TOTAL_SCORE)
                .promptToModel().put("Prompt3", "Model3"));
    }

    @Test 
    void testConstructorAreUnmodifiableUnassignedPromptIds() {
        assertThrows(UnsupportedOperationException.class, 
            () -> new BatchAssignment(PROMPT_TO_MODEL, UNASSIGNED_PROMPT_IDS, TOTAL_SCORE)
                .unassignedPromptIds().add("Prompt4"));
    }

    @Test
    void testConstructorWithEmptyCollections() {
        BatchAssignment result = new BatchAssignment(
            Map.of(), List.of(), 0.0);

        assertEquals(Map.of(), result.promptToModel());
        assertEquals(List.of(), result.unassignedPromptIds());
    }

    @Test 
    void testConstructorWithValidParameters() {
        BatchAssignment obj = new BatchAssignment(PROMPT_TO_MODEL, UNASSIGNED_PROMPT_IDS, TOTAL_SCORE);
        assertEquals(PROMPT_TO_MODEL, obj.promptToModel());
        assertEquals(UNASSIGNED_PROMPT_IDS, obj.unassignedPromptIds());
        assertEquals(TOTAL_SCORE, obj.totalScore());
    }
}
