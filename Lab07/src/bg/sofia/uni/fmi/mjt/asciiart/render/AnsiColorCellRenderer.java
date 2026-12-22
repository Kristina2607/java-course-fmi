package bg.sofia.uni.fmi.mjt.asciiart.render;

import bg.sofia.uni.fmi.mjt.asciiart.RgbUtils;

public class AnsiColorCellRenderer implements CellRenderer {

    private static final String ANSI_COLOR_PREFIX = "\u001B[38;2;";
    private static final String ANSI_RESET = "\u001B[0m";
    
    public AnsiColorCellRenderer() {
    }

    public void appendCell(StringBuilder output, char symbol, int rgb) {
        if (output == null) {
            throw new IllegalArgumentException("Output cannot be null");
        }
        
        int red = RgbUtils.getRed(rgb);
        int green = RgbUtils.getGreen(rgb);
        int blue = RgbUtils.getBlue(rgb);

        output.append(ANSI_COLOR_PREFIX).append(red).append(';')
            .append(green).append(';')
            .append(blue).append('m');
        output.append(symbol);
    }

    public void endRow(StringBuilder output) {
        if (output == null) {
            throw new IllegalArgumentException("Output cannot be null");
        }

        output.append(ANSI_RESET);
    }
}
