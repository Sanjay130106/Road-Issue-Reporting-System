package com.roadissue.service;

import com.roadissue.exception.NotFoundException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.Locale;
import java.util.UUID;
import java.util.regex.Pattern;

/** Validates image content and stores uploads under generated, confined file paths. */
@Service
public class FileStorageService {

    private static final long MAX_FILE_SIZE_BYTES = 10L * 1024 * 1024;
    private static final Pattern GENERATED_FILENAME = Pattern.compile(
            "[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}\\.(png|jpg|gif)");

    private final Path uploadRoot;

    public FileStorageService(@Value("${roadissue.upload-directory:./uploads}") String uploadDirectory) {
        this.uploadRoot = Path.of(uploadDirectory).toAbsolutePath().normalize();
    }

    /** Stores an optional image and returns the path value used by the existing Issue.photo column. */
    public String store(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            return null;
        }
        if (file.getSize() > MAX_FILE_SIZE_BYTES) {
            throw new IllegalArgumentException("Photo must be 10 MB or smaller.");
        }

        String originalFilename = file.getOriginalFilename();
        String submittedExtension = submittedExtension(originalFilename);
        try {
            byte[] content = file.getBytes();
            if (content.length == 0 || content.length > MAX_FILE_SIZE_BYTES) {
                throw new IllegalArgumentException("Photo must be 10 MB or smaller.");
            }

            String detectedExtension = detectImageExtension(content);
            if (!extensionsMatch(submittedExtension, detectedExtension)) {
                throw new IllegalArgumentException("Photo extension does not match its image content.");
            }
            if (ImageIO.read(new ByteArrayInputStream(content)) == null) {
                throw new IllegalArgumentException("The uploaded file is not a valid PNG, JPG or GIF image.");
            }

            String filename = UUID.randomUUID() + "." + detectedExtension;
            Path destination = confinedPath(filename);
            Files.createDirectories(uploadRoot);
            Files.write(destination, content, StandardOpenOption.CREATE_NEW, StandardOpenOption.WRITE);
            return "uploads/" + filename;
        } catch (IOException exception) {
            throw new IllegalStateException("The photo could not be stored.", exception);
        }
    }

    public StoredImage load(String filename) {
        if (filename == null || !GENERATED_FILENAME.matcher(filename).matches()) {
            throw new NotFoundException("Photo not found.");
        }
        Path imagePath = confinedPath(filename);
        if (!Files.isRegularFile(imagePath, LinkOption.NOFOLLOW_LINKS)) {
            throw new NotFoundException("Photo not found.");
        }
        String extension = filename.substring(filename.lastIndexOf('.') + 1);
        MediaType mediaType = switch (extension) {
            case "png" -> MediaType.IMAGE_PNG;
            case "jpg" -> MediaType.IMAGE_JPEG;
            case "gif" -> MediaType.IMAGE_GIF;
            default -> throw new NotFoundException("Photo not found.");
        };
        Resource resource = new FileSystemResource(imagePath);
        return new StoredImage(resource, mediaType);
    }

    public void delete(String storedPath) {
        if (storedPath == null || !storedPath.startsWith("uploads/")) {
            return;
        }
        String filename = storedPath.substring("uploads/".length());
        if (!GENERATED_FILENAME.matcher(filename).matches()) {
            return;
        }
        try {
            Files.deleteIfExists(confinedPath(filename));
        } catch (IOException ignored) {
            // A failed cleanup must not hide the original database error.
        }
    }

    private String submittedExtension(String originalFilename) {
        if (originalFilename == null || originalFilename.isBlank()
                || originalFilename.contains("/") || originalFilename.contains("\\")
                || originalFilename.contains("..")) {
            throw new IllegalArgumentException("Choose a PNG, JPG, JPEG or GIF photo.");
        }
        int dot = originalFilename.lastIndexOf('.');
        if (dot < 0 || dot == originalFilename.length() - 1) {
            throw new IllegalArgumentException("Choose a PNG, JPG, JPEG or GIF photo.");
        }
        String extension = originalFilename.substring(dot + 1).toLowerCase(Locale.ROOT);
        if (!extension.equals("png") && !extension.equals("jpg")
                && !extension.equals("jpeg") && !extension.equals("gif")) {
            throw new IllegalArgumentException("Only PNG, JPG, JPEG and GIF photos are allowed.");
        }
        return extension;
    }

    private String detectImageExtension(byte[] content) {
        if (content.length >= 8
                && (content[0] & 0xff) == 0x89 && content[1] == 0x50 && content[2] == 0x4e
                && content[3] == 0x47 && content[4] == 0x0d && content[5] == 0x0a
                && content[6] == 0x1a && content[7] == 0x0a) {
            return "png";
        }
        if (content.length >= 3
                && (content[0] & 0xff) == 0xff && (content[1] & 0xff) == 0xd8
                && (content[2] & 0xff) == 0xff) {
            return "jpg";
        }
        if (content.length >= 6) {
            String signature = new String(content, 0, 6, java.nio.charset.StandardCharsets.US_ASCII);
            if (signature.equals("GIF87a") || signature.equals("GIF89a")) {
                return "gif";
            }
        }
        throw new IllegalArgumentException("The uploaded file is not a PNG, JPG or GIF image.");
    }

    private boolean extensionsMatch(String submitted, String detected) {
        if (detected.equals("jpg")) {
            return submitted.equals("jpg") || submitted.equals("jpeg");
        }
        return submitted.equals(detected);
    }

    private Path confinedPath(String filename) {
        Path path = uploadRoot.resolve(filename).normalize();
        if (!path.startsWith(uploadRoot)) {
            throw new NotFoundException("Photo not found.");
        }
        return path;
    }

    public record StoredImage(Resource resource, MediaType mediaType) {
    }
}
