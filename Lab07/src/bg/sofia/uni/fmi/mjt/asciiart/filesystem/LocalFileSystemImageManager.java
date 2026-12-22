package bg.sofia.uni.fmi.mjt.asciiart.filesystem;

import java.awt.image.BufferedImage;
import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardOpenOption;
import java.util.List;
import java.util.ArrayList;

import javax.imageio.ImageIO;

public class LocalFileSystemImageManager implements FileSystemImageManager {
    
    private boolean isSupportedFormat(File imageFile) {
        String name = imageFile.getName().toLowerCase();
        return name.endsWith(".jpg") 
            || name.endsWith(".jpeg")
            || name.endsWith(".png")
            || name.endsWith(".bmp");
    }

    public LocalFileSystemImageManager() {
    }

    public BufferedImage loadImage(File imageFile) throws IOException {
        if (imageFile == null) {
            throw new IllegalArgumentException("File cannot be null");
        }

        if (!imageFile.exists() || !imageFile.isFile()) {
            throw new IOException("Invalid image file");
        }

        if (!isSupportedFormat(imageFile)) {
            throw new IOException("Unsupported image format");
        }

        BufferedImage image = ImageIO.read(imageFile);
        if (image == null) {
            throw new IOException("Unable to read image");
        }

        return image;
    }

    public List<BufferedImage> loadImagesFromDirectory(File imagesDirectory) throws IOException {
        if (imagesDirectory == null) {
            throw new IllegalArgumentException("File cannot be null");
        }

        if (!imagesDirectory.exists() || !imagesDirectory.isDirectory()) {
            throw new IOException("Invalid image file");
        }

        File[] files = imagesDirectory.listFiles();
        if (files == null) {
            throw new IOException("Invalid files");
        }

        List<BufferedImage> images = new ArrayList<>();

        for (File file : files) {
            BufferedImage image = loadImage(file);
            images.add(image);
        }
        return images;
    }

    public void saveAsciiArt(String asciiArt, File textFile) throws IOException {
        if (asciiArt == null || textFile == null) {
            throw new IllegalArgumentException("Inavlid parameters");
        }

        File parent = textFile.getParentFile();
        if (parent != null && !parent.isDirectory()) {
            throw new IOException("Invalid parent directory");
        }

        try (BufferedWriter writer = Files.newBufferedWriter(
                textFile.toPath(), StandardCharsets.UTF_8, 
                StandardOpenOption.CREATE_NEW)) {
            writer.write(asciiArt);
        }
    }
    
}
