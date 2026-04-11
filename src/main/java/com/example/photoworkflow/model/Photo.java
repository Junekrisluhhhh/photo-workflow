package com.example.photoworkflow.model;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
public class Photo {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;
    private String fileName;
    private String category;
    private String aperture;
    private String shutterSpeed;
    private Integer iso;
    private String focalLength;
    private String dateTaken;

    // Cloudinary fields instead of byte array
    private String cloudinaryUrl;
    private String cloudinaryPublicId;
}
