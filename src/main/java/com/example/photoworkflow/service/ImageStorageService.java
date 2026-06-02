package com.example.photoworkflow.service;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;

@Service
public class ImageStorageService {

    @SuppressWarnings("unchecked")
    public Map<String, Object> uploadImage(MultipartFile file, String category) throws IOException {
        Path uploadsDir = Paths.get("uploads", category);
        Files.createDirectories(uploadsDir);
        String filename = System.currentTimeMillis() + "_" + file.getOriginalFilename();
        Path out = uploadsDir.resolve(filename);
        Files.write(out, file.getBytes());

        Map<String, Object> result = new HashMap<>();
        result.put("url", "/uploads/" + category + "/" + filename);
        result.put("public_id", "local/" + category + "/" + filename);
        return result;
    }

    public void deleteImage(String publicId) throws IOException {
        if (publicId != null && publicId.startsWith("local/")) {
            String relative = publicId.substring("local/".length());
            Path p = Paths.get("uploads").resolve(relative);
            Files.deleteIfExists(p);
        }
    }

    public String getImageUrl(String publicId) {
        if (publicId != null && publicId.startsWith("local/")) {
            String relative = publicId.substring("local/".length());
            return "/uploads/" + relative;
        }
        return publicId != null ? publicId : "";
    }

    public String getImageUrl(String publicId, int width, int height) {
        if (publicId != null && publicId.startsWith("local/")) {
            String relative = publicId.substring("local/".length());
            return "/uploads/" + relative;
        }
        return publicId != null ? publicId : "";
    }
}
