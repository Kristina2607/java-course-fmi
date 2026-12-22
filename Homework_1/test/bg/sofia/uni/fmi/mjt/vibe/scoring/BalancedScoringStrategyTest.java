package bg.sofia.uni.fmi.mjt.vibe.scoring;
 
import java.math.BigDecimal;
import java.util.Set;
 
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertEquals;
 
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
 
import bg.sofia.uni.fmi.mjt.vibe.entity.Model;
import bg.sofia.uni.fmi.mjt.vibe.entity.Prompt;
import bg.sofia.uni.fmi.mjt.vibe.entity.Capability;
 
public class BalancedScoringStrategyTest {
    private static final int LATENCY_MILLIS = 1000;
    private static final double EXPECTED_SCORE_LARGE = 0.64;
    private static final double EXPECTED_SCORE_SMALL = 0.59;
    private static final double DELTA = 0.000001;
 
    private static final Set<Capability> CAPABILITIES =
        Set.of(Capability.CODING);
 
    private Model model;
    private Prompt prompt;
    private ScoringStrategy strategy;
 
    @BeforeEach
    void setUp() {
        strategy = new BalancedScoringStrategy();
 
        model = new Model("Model1", CAPABILITIES,
            new BigDecimal("2"), LATENCY_MILLIS,
            100, 0.8, 2);
 
        prompt = new Prompt("Prompt1", CAPABILITIES,
            50, new BigDecimal("5"), 2000);
    }
 
    @Test
    void testScoreWithNullModel() {
        assertThrows(IllegalArgumentException.class,
            () -> strategy.score(null, prompt));
    }
 
    @Test
    void testScoreWithNullPrompt() {
        assertThrows(IllegalArgumentException.class,
            () -> strategy.score(model, null));
    }
 
    @Test
    void testScoreWithValidParameters() {
        assertEquals(EXPECTED_SCORE_LARGE,
            strategy.score(model, prompt), DELTA);
    }
 
    @Test
    void testScoreWithHeadroomBelowOne() {
        Model smallContextModel = new Model("Model2", CAPABILITIES, new BigDecimal("2"),
            LATENCY_MILLIS, 75, 0.8, 2);
 
        assertEquals(EXPECTED_SCORE_SMALL, strategy.score(smallContextModel, prompt), DELTA);
    }
 
    @Test
    void testScoreWithHeadroomAboveOne() {
        Model largeContextModel = new Model("Model2", CAPABILITIES, new BigDecimal("2"),
            LATENCY_MILLIS, 200, 0.8, 2);
 
        assertEquals(EXPECTED_SCORE_LARGE, strategy.score(largeContextModel, prompt), DELTA);
    }
}
