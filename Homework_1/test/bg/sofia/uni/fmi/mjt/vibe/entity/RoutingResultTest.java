package bg.sofia.uni.fmi.mjt.vibe.entity;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class RoutingResultTest {
    private static final double SCORE = 0.8;
    private static final Set<Capability> CAPABILITIES =
        Set.of(Capability.CODING);

    private Prompt prompt;
    private Model chosenModel;
    private Model alternativeModel;
    private RoutingResult result;

    @BeforeEach
    void setUp() {
        prompt = new Prompt("Prompt1", CAPABILITIES,
            10, new BigDecimal("5"), 100);

        chosenModel = new Model("Model1", CAPABILITIES,
            new BigDecimal("1"), 50, 20, 0.9, 2);

        alternativeModel = new Model("Model2", CAPABILITIES,
            new BigDecimal("2"), 80, 20, 0.7, 2);

        result = new RoutingResult(prompt, chosenModel,
            SCORE, List.of(alternativeModel));
    }

    @Test 
    void testConstructorWithNullPrompt() {
        assertThrows(IllegalArgumentException.class,
            () -> new RoutingResult(null, chosenModel,
            SCORE, List.of(alternativeModel)));
    }

    @Test
    void testConstructorWithNullChosenModel() {
        assertThrows(IllegalArgumentException.class,
            () -> new RoutingResult(prompt, null,
            SCORE, List.of(alternativeModel)));
    }

    @Test
    void testConstructorWithNullAlternatives() {
        assertThrows(IllegalArgumentException.class,
            () -> new RoutingResult(prompt, chosenModel,
            SCORE, null));
    }

    @Test
    void testConstructorWithNegativeScore() {
        assertThrows(IllegalArgumentException.class,
            () -> new RoutingResult(prompt, chosenModel,
            -1.0, List.of(alternativeModel)));
    }

    @Test
    void testConstructorWithZeroScore() {
        RoutingResult zeroScoreResult = new RoutingResult(
            prompt, chosenModel, 0.0, List.of());

        assertEquals(0.0, zeroScoreResult.score());
    }

    @Test
    void testConstructorWithEmptyAlternatives() {
        RoutingResult emptyAlternativesResult =
            new RoutingResult(prompt, chosenModel, SCORE, List.of());

        assertEquals(List.of(), emptyAlternativesResult.alternatives());
    }

    @Test
    void testConstructorWithValidArguments() {
        assertEquals(prompt, result.prompt());
        assertEquals(chosenModel, result.chosenModel());
        assertEquals(SCORE, result.score());
        assertEquals(List.of(alternativeModel),
            result.alternatives());
    }

    @Test
    void testConstructorMakesDefensiveCopy() {
        List<Model> original = new ArrayList<>();
        original.add(alternativeModel);

        RoutingResult routingResult = new RoutingResult(
            prompt, chosenModel, SCORE, original);

        original.clear();

        assertEquals(List.of(alternativeModel),
            routingResult.alternatives());
    }

    @Test
    void testAlternativesAreUnmodifiable() {
        assertThrows(UnsupportedOperationException.class,
            () -> result.alternatives().add(chosenModel));
    }

}
