import java.io.File;
import java.awt.image.BufferedImage;

import bg.sofia.uni.fmi.mjt.asciiart.AsciiArtConverter;
import bg.sofia.uni.fmi.mjt.asciiart.DefaultAsciiArtConverter;
import bg.sofia.uni.fmi.mjt.asciiart.brightness.BrightnessConverter;
import bg.sofia.uni.fmi.mjt.asciiart.brightness.LuminanceBrightness;
import bg.sofia.uni.fmi.mjt.asciiart.filesystem.FileSystemImageManager;
import bg.sofia.uni.fmi.mjt.asciiart.filesystem.LocalFileSystemImageManager;
import bg.sofia.uni.fmi.mjt.asciiart.ramp.CharacterRamp;
import bg.sofia.uni.fmi.mjt.asciiart.ramp.DensityRamp;
import bg.sofia.uni.fmi.mjt.asciiart.render.AnsiColorCellRenderer;
import bg.sofia.uni.fmi.mjt.asciiart.render.PlainCellRenderer;

public class App {
    public static void main(String[] args) throws Exception {
        FileSystemImageManager fsImageManager = new LocalFileSystemImageManager();

        BufferedImage image = fsImageManager.loadImage(new File("car.png"));

        BrightnessConverter brightness = new LuminanceBrightness();
        CharacterRamp ramp = new DensityRamp();

        AsciiArtConverter plain = new DefaultAsciiArtConverter(brightness, ramp, new PlainCellRenderer());
        String asciiArt = plain.convert(image, 100);
        System.out.println(asciiArt);
        fsImageManager.saveAsciiArt(asciiArt, new File("car.txt"));

        AsciiArtConverter color = new DefaultAsciiArtConverter(brightness, ramp, new AnsiColorCellRenderer());
        String colored = color.convert(image, 100);
        fsImageManager.saveAsciiArt(colored, new File("car-color.txt"));
    }
}
