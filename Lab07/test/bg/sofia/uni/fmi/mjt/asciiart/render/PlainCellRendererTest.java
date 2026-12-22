package  bg.sofia.uni.fmi.mjt.asciiart.render;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PlainCellRendererTest {
    private CellRenderer renderer;
    private StringBuilder output;

    @BeforeEach
    void setUp() {
        renderer = new PlainCellRenderer();
        output = new StringBuilder();
    }

    @Test
    void testAppendCellWithNullOutput() {
        assertThrows(IllegalArgumentException.class,
            () -> renderer.appendCell(null, '@', 0));
    }

    @Test
    void testAppendCell() {
        renderer.appendCell(output, '@', 0xFF0000);
        assertEquals("@", output.toString());
    }

    @Test
    void testAppendMultipleCells() {
        renderer.appendCell(output, '@', 0xFF0000);
        renderer.appendCell(output, '#', 0x00FF00);
        renderer.appendCell(output, '.', 0x0000FF);

        assertEquals("@#.", output.toString());
    }

    @Test
    void testAppendCellNotEmptyOutput() {
        output.append("@#.");
        renderer.appendCell(output, '+', 0x0000FF);

        assertEquals("@#.+", output.toString());
    }

    @Test
    void testEndRowDoesNotModifyOutput() {
        output.append("@#.");
        renderer.endRow(output);

        assertEquals("@#.", output.toString(),
            "Ending a row should not modify the output");
    }

    @Test
    void testEndRowWithNullOutput() {
        assertThrows(IllegalArgumentException.class,
            () -> renderer.endRow(null));
    }
}
