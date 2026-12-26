package az.avtoservis.service;

import az.avtoservis.model.RuleException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Iterator;
import java.util.UUID;

/**
 * Şəkilləri diskdə saxlayır. Hər şəkil yenidən JPEG kimi yazılır:
 * şəkil olmayan fayl keçmir, içindəki GPS məlumatı silinir.
 */
@Component
public class PhotoStorage {
    private static final int MAX_SIDE = 1600;
    private static final long MAX_PIXELS = 50_000_000;

    private final Path folder;

    public PhotoStorage(@Value("${app.data-dir}") String dataDir) {
        this.folder = Path.of(dataDir, "photos").toAbsolutePath();
    }

    public String save(byte[] bytes) {
        try {
            BufferedImage image = shrink(read(bytes));
            Files.createDirectories(folder);
            String fileName = UUID.randomUUID() + ".jpg";
            ImageIO.write(image, "jpg", folder.resolve(fileName).toFile());
            return fileName;
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    public byte[] load(String fileName) {
        try {
            return Files.readAllBytes(folder.resolve(fileName));
        } catch (IOException e) {
            throw new NotFoundException();
        }
    }

    public void delete(String fileName) {
        try {
            Files.deleteIfExists(folder.resolve(fileName));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private BufferedImage read(byte[] bytes) {
        try (ImageInputStream input = ImageIO.createImageInputStream(new ByteArrayInputStream(bytes))) {
            Iterator<ImageReader> readers = ImageIO.getImageReaders(input);
            if (readers.hasNext()) {
                ImageReader reader = readers.next();
                try {
                    reader.setInput(input);
                    if ((long) reader.getWidth(0) * reader.getHeight(0) <= MAX_PIXELS) {
                        return reader.read(0);
                    }
                } finally {
                    reader.dispose();
                }
            }
        } catch (IOException | RuntimeException e) {
            // zədəli fayl: aşağıdakı ümumi mesaj göstərilir
        }
        throw new RuleException("Şəkil oxunmadı. JPEG və ya PNG seçin");
    }

    private BufferedImage shrink(BufferedImage source) {
        double scale = Math.min(1.0, (double) MAX_SIDE / Math.max(source.getWidth(), source.getHeight()));
        int width = Math.max(1, (int) (source.getWidth() * scale));
        int height = Math.max(1, (int) (source.getHeight() * scale));
        BufferedImage result = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = result.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g.drawImage(source, 0, 0, width, height, Color.WHITE, null);
        g.dispose();
        return result;
    }
}
