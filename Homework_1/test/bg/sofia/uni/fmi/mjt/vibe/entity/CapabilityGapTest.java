package bg.sofia.uni.fmi.mjt.vibe.entity;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

public class CapabilityGapTest {
    private static final int UNLOCKED_PROMPT_COUNT = 3;
    private static final Capability CAPABILITY = Capability.AUDIO;

    @Test 
    void testConstructorWithNullCapability() {
        assertThrows(IllegalArgumentException.class, 
            () -> new CapabilityGap(null, UNLOCKED_PROMPT_COUNT));
    } 

    @Test 
    void testConstructorWithNegativeUnlockedPromptCount() {
        assertThrows(IllegalArgumentException.class, 
            () -> new CapabilityGap(CAPABILITY, -1));
    } 

    @Test 
    void testConstructorWithValidParameters() {
        CapabilityGap obj = new CapabilityGap(CAPABILITY, UNLOCKED_PROMPT_COUNT);
        assertEquals(CAPABILITY, obj.capability());
        assertEquals(UNLOCKED_PROMPT_COUNT, obj.unlockedPromptCount());
    }
}
