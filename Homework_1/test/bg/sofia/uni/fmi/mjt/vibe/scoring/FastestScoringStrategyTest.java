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
 
public class FastestScoringStrategyTest {
    private static final int LATENCY_MILLIS = 1000;
    private static final double EXPECTED_SCORE = 0.5;
    private static final double DELTA = 0.000001;
 
    private static final Set<Capability> CAPABILITIES =
        Set.of(Capability.CODING);
 
    private Model model;
    private Prompt prompt;
    private ScoringStrategy strategy;
 
    @BeforeEach
    void setUp() {
        strategy = new FastestScoringStrategy();
 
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
        assertEquals(EXPECTED_SCORE,
            strategy.score(model, prompt), DELTA);
    }
 
    @Test
    void testScoreWithZeroLatency() {
        Model zeroLatencyModel = new Model("Model2",
            CAPABILITIES, new BigDecimal("2"),
            0, 100, 0.8, 2);
 
        assertEquals(1.0,
            strategy.score(zeroLatencyModel, prompt), DELTA);
    }
}