package com.example.photoworkflow.service;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;

/**
 * Stores uploaded images in the local filesystem under the uploads/ directory.
 *
 * Returned map keys:
 *   "url"       — the relative URL path used by the browser to load the image (/uploads/...)
 *   "public_id" — an internal key used by deleteImage() to locate the file on disk
 *
 * To switch to cloud storage (e.g. Cloudinary, S3) replace the body of uploadImage()
 * and deleteImage() without changing any callers in PhotoController.
 */
@Service
public class ImageStorageService {

    @SuppressWarnings("unchecked")
    public Map<String, Object> uploadImage(MultipartFile file, String category) throws IOException {
        // Build category sub-directory: uploads/{category}/
        Path uploadsDir = Paths.get("uploads", category);
        Files.createDirectories(uploadsDir);

        // Unique filename to avoid collisions
        String filename = System.currentTimeMillis() + "_" + file.getOriginalFilename();
        Path outPath = uploadsDir.resolve(filename);
        Files.write(outPath, file.getBytes());

        Map<String, Object> result = new HashMap<>();
        result.put("url",       "/uploads/" + category + "/" + filename);
        result.put("public_id", "local/" + category + "/" + filename);
        return result;
    }

    public void deleteImage(String publicId) throws IOException {
        if (publicId == null) return;
        if (publicId.startsWith("local/")) {
            String relative = publicId.substring("local/".length()); // e.g. "Street/12345_photo.jpg"
            Path filePath = Paths.get("uploads").resolve(relative);
            Files.deleteIfExists(filePath);
        }
        // For external URLs / cloud IDs: no-op (extend here for cloud providers)
    }

    public String getImageUrl(String publicId) {
        if (publicId != null && publicId.startsWith("local/")) {
            return "/uploads/" + publicId.substring("local/".length());
        }
        return publicId != null ? publicId : "";
    }
}
