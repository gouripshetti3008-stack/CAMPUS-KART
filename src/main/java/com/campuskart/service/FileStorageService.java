package com.campuskart.service;

import com.campuskart.exception.ApiException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

@Service
public class FileStorageService {

    private static final long MAX_IMAGE_SIZE_BYTES = 5L * 1024L * 1024L; // 5 MB
    private static final Set<String> ALLOWED_EXTENSIONS = Set.of("jpg", "jpeg", "png", "webp");
    private static final Set<String> ALLOWED_MIME_TYPES = Set.of("image/jpeg", "image/jpg", "image/png", "image/webp");

    private final Path uploadDir;

    public FileStorageService(@Value("${campuskart.upload.dir:uploads/products}") String uploadDir) {
        this.uploadDir = Paths.get(uploadDir).toAbsolutePath().normalize();
        try {
            Files.createDirectories(this.uploadDir);
        } catch (IOException ex) {
            throw new IllegalStateException("Could not initialize upload directory.", ex);
        }
    }

    /**
     * Stores an optional product image. Returns null when no file is provided.
     */
    public String storeOptionalProductImage(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            return null;
        }

        if (file.getSize() > MAX_IMAGE_SIZE_BYTES) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Image file size must not exceed 5 MB.");
        }

        String originalName = file.getOriginalFilename();
        String extension = extractSafeExtension(originalName);
        if (!ALLOWED_EXTENSIONS.contains(extension)) {
            throw new ApiException(
                HttpStatus.BAD_REQUEST,
                "Unsupported image format. Only JPG, JPEG, PNG, and WEBP files are allowed."
            );
        }

        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_MIME_TYPES.contains(contentType.toLowerCase(Locale.ROOT))) {
            throw new ApiException(
                HttpStatus.BAD_REQUEST,
                "Invalid image content type. Executable and non-image files are not allowed."
            );
        }

        if (!matchesImageMagicBytes(file, extension)) {
            throw new ApiException(
                HttpStatus.BAD_REQUEST,
                "Uploaded file contents do not match a valid JPG, PNG, or WEBP image."
            );
        }

        String uniqueFilename = UUID.randomUUID() + "." + extension;
        Path targetPath = this.uploadDir.resolve(uniqueFilename).normalize();
        if (!targetPath.startsWith(this.uploadDir)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Invalid file storage path.");
        }

        try (InputStream in = file.getInputStream()) {
            Files.copy(in, targetPath, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException ex) {
            throw new ApiException(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to store uploaded product image.");
        }

        return "/uploads/products/" + uniqueFilename;
    }

    private String extractSafeExtension(String filename) {
        if (filename == null || !filename.contains(".")) {
            return "";
        }
        String cleanName = Paths.get(filename).getFileName().toString();
        int dotIndex = cleanName.lastIndexOf('.');
        if (dotIndex < 0 || dotIndex == cleanName.length() - 1) {
            return "";
        }
        return cleanName.substring(dotIndex + 1).toLowerCase(Locale.ROOT);
    }

    private boolean matchesImageMagicBytes(MultipartFile file, String extension) {
        byte[] header = new byte[12];
        try (InputStream in = file.getInputStream()) {
            int read = in.read(header);
            if (read < 4) {
                return false;
            }
            if ("jpg".equals(extension) || "jpeg".equals(extension)) {
                return (header[0] & 0xFF) == 0xFF
                    && (header[1] & 0xFF) == 0xD8
                    && (header[2] & 0xFF) == 0xFF;
            }
            if ("png".equals(extension)) {
                return read >= 8
                    && (header[0] & 0xFF) == 0x89
                    && header[1] == 0x50
                    && header[2] == 0x4E
                    && header[3] == 0x47
                    && header[4] == 0x0D
                    && header[5] == 0x0A
                    && header[6] == 0x1A
                    && header[7] == 0x0A;
            }
            if ("webp".equals(extension)) {
                return read >= 12
                    && header[0] == 'R' && header[1] == 'I' && header[2] == 'F' && header[3] == 'F'
                    && header[8] == 'W' && header[9] == 'E' && header[10] == 'B' && header[11] == 'P';
            }
            return false;
        } catch (IOException ex) {
            return false;
        }
    }
}
