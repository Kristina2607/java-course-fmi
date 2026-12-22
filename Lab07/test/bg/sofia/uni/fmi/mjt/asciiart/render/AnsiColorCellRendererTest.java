package  bg.sofia.uni.fmi.mjt.asciiart.render;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AnsiColorCellRendererTest {
    private CellRenderer renderer;
    private StringBuilder output;

    @BeforeEach
    void setUp() {
        renderer = new AnsiColorCellRenderer();
        output = new StringBuilder();
    }

    @Test
    void testAppendCellWithNullOutput() {
        assertThrows(IllegalArgumentException.class,
            () -> renderer.appendCell(null, '@', 0));
    }

    @Test
    void testAppendCellRedColor() {
        renderer.appendCell(output, '@', 0xFF0000);
        assertEquals("\u001B[38;2;255;0;0m@", output.toString());
    }

    @Test
    void testAppendCellBlueColor() {
        renderer.appendCell(output, '@', 0x0000FF);
        assertEquals("\u001B[38;2;0;0;255m@", output.toString());
    }

    @Test
    void testAppendCellRandomColor() {
        renderer.appendCell(output, '@', 0x6496C8);
        assertEquals("\u001B[38;2;100;150;200m@", output.toString());
    }

    @Test
    void testAppendMultipleCells() {
        renderer.appendCell(output, '@', 0xFF0000);
        renderer.appendCell(output, '#', 0x00FF00);
        renderer.appendCell(output, '.', 0x0000FF);

        assertEquals("\u001B[38;2;255;0;0m@" 
                + "\u001B[38;2;0;255;0m#" 
                + "\u001B[38;2;0;0;255m.", output.toString());
    }

    @Test
    void testEndRowNotEmptyOutput() {
        output.append("@#.");
        renderer.endRow(output);

        assertEquals("@#.\u001B[0m", output.toString(),
            "The renderer should append the ANSI reset sequence");
    }

    @Test
    void testEndRowEmptyOutput() {
        renderer.endRow(output);
        assertEquals("\u001B[0m", output.toString());
    }

    @Test
    void testEndRowWithNullOutput() {
        assertThrows(IllegalArgumentException.class,
            () -> renderer.endRow(null));
    }
}
