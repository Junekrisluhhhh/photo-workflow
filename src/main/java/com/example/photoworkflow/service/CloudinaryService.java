package com.example.photoworkflow.service;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import com.example.photoworkflow.model.Photo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;

@Service
public class CloudinaryService {

    @Autowired
    private Cloudinary cloudinary;

    public Map<String, Object> uploadImage(MultipartFile file, String category) throws IOException {
        // Create a unique public ID for the image
        String publicId = "photo-workflow/" + category + "/" + System.currentTimeMillis() + "_" + file.getOriginalFilename();

        Map<String, Object> uploadParams = ObjectUtils.asMap(
            "public_id", publicId,
            "folder", "photo-workflow/" + category,
            "resource_type", "image"
        );

        return cloudinary.uploader().upload(file.getBytes(), uploadParams);
    }

    public void deleteImage(String publicId) throws IOException {
        cloudinary.uploader().destroy(publicId, ObjectUtils.emptyMap());
    }

    public String getImageUrl(String publicId) {
        return cloudinary.url().generate(publicId);
    }

    public String getImageUrl(String publicId, int width, int height) {
        return cloudinary.url()
                .transformation(new com.cloudinary.Transformation()
                        .width(width)
                        .height(height)
                        .crop("fill"))
                .generate(publicId);
    }
}