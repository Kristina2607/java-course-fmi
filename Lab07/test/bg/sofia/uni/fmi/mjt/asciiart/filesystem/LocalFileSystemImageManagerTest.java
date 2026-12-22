package bg.sofia.uni.fmi.mjt.asciiart.filesystem;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import javax.imageio.ImageIO;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class LocalFileSystemImageManagerTest {

    private FileSystemImageManager manager;

    @TempDir
    Path tempDir;

    @BeforeEach
    void setUp() {
        manager = new LocalFileSystemImageManager();
    }

    @Test
    void testSaveAsciiArt() throws IOException {
        Path file = tempDir.resolve("ascii.txt");
        String asciiArt = "@@@\n###";

        manager.saveAsciiArt(asciiArt, file.toFile());

        assertEquals(asciiArt, Files.readString(file));
    }

    @Test
    void testSaveAsciiArtWithExistingFile() throws IOException {
        Path file = tempDir.resolve("ascii.txt");
        Files.writeString(file, "Original content");

        assertThrows(IOException.class,
            () -> manager.saveAsciiArt("@@@", file.toFile()));

        assertEquals("Original content", Files.readString(file));
    }

    @Test
    void testSaveAsciiArtWithMissingParentDirectory() {
        Path file = tempDir.resolve("missing/ascii.txt");

        assertThrows(IOException.class,
            () -> manager.saveAsciiArt("@@@", file.toFile()));
    }

    @Test
    void testSaveAsciiArtWithNullText() {
        assertThrows(IllegalArgumentException.class, 
            () -> manager.saveAsciiArt(null, tempDir.resolve("ascii.txt").toFile()));
    }

    @Test
    void testSaveAsciiArtWithNullFile() {
        assertThrows(IllegalArgumentException.class, 
            () -> manager.saveAsciiArt("@@@", null));
    }

    @Test
    void testSaveEmptyAsciiArt() throws IOException {
        Path file = tempDir.resolve("ascii.txt");

        manager.saveAsciiArt("", file.toFile());
        assertTrue(Files.exists(file));
        assertEquals("", Files.readString(file));
    }

    private Path createImageFile(String fileName, String format) throws IOException {
        BufferedImage image = new BufferedImage(4, 4, BufferedImage.TYPE_INT_RGB);

        Path file = tempDir.resolve(fileName);
        ImageIO.write(image, format, file.toFile());
        return file;
    }

    @Test
    void testLoadPngImage() throws IOException {
        Path file = createImageFile("image.png", "png");

        BufferedImage image = manager.loadImage(file.toFile());

        assertEquals(4, image.getWidth());
        assertEquals(4, image.getHeight());
    }

    @Test
    void testLoadJpegImage() throws IOException {
        Path file = createImageFile("image.jpeg", "jpeg");

        BufferedImage image = manager.loadImage(file.toFile());

        assertEquals(4, image.getWidth());
        assertEquals(4, image.getHeight());
    }

    @Test
    void testLoadBmpImage() throws IOException {
        Path file = createImageFile("image.bmp", "bmp");

        BufferedImage image = manager.loadImage(file.toFile());

        assertEquals(4, image.getWidth());
        assertEquals(4, image.getHeight());
    }

    @Test
    void testLoadImageWithUnsupportedFormat() throws IOException {
        Path file = createImageFile("image.gif", "gif");

        assertThrows(IOException.class,
            () -> manager.loadImage(file.toFile()));
    }

    @Test
    void testLoadInvalidImage() throws IOException {
        Path file = tempDir.resolve("image.png");
        Files.writeString(file, "This is not an image");

        assertThrows(IOException.class,
            () -> manager.loadImage(file.toFile()));
    }

    @Test
    void testLoadImageWithNullFile() throws IOException {
        assertThrows(IllegalArgumentException.class,
            () -> manager.loadImage(null));
    }

    @Test
    void testLoadImageWithNonExistingImage() throws IOException {
        Path file = tempDir.resolve("Missing.png");

        assertThrows(IOException.class,
            () -> manager.loadImage(file.toFile()));
    }

    @Test
    void testLoadImageWithDirectory() throws IOException {
        assertThrows(IOException.class,
            () -> manager.loadImage(tempDir.toFile()));
    }

    @Test
    void testLoadImagesFromDirectory() throws IOException {
        createImageFile("first.png", "png");
        createImageFile("second.jpg", "jpeg");

        assertEquals(2, manager.loadImagesFromDirectory(tempDir.toFile()).size());
    }

    @Test
    void testLoadImagesFromEmptyDirectory() throws IOException {
        assertTrue(manager.loadImagesFromDirectory(tempDir.toFile()).isEmpty());
    }

    @Test
    void testLoadImagesFromDirectoryWithInvalidFile() throws IOException {
        createImageFile("image.png", "png");

        Files.writeString(tempDir.resolve("invalid.txt"), "Text");

        assertThrows(IOException.class,
            () -> manager.loadImagesFromDirectory(tempDir.toFile()));
    }

    @Test
    void testLoadImagesFromDirectoryWithNullFile() throws IOException {
        assertThrows(IllegalArgumentException.class,
            () -> manager.loadImagesFromDirectory(null));
    }

    @Test
    void testLoadImagesFromDirectoryWithNonExistingDir() throws IOException {
        Path directory = tempDir.resolve("missing");

        assertThrows(IOException.class,
            () -> manager.loadImagesFromDirectory(directory.toFile()));
    }

    @Test
    void testLoadImagesFromDirectoryWithFile() throws IOException {
        Path file = createImageFile("image.png", "png");

        assertThrows(IOException.class, 
            () -> manager.loadImagesFromDirectory(file.toFile()));
    }
}