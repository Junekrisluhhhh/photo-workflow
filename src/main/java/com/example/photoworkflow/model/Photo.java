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
    private String cameraModel;
    private String lensModel;

    @Column(length = 1000)
    private String description;

    // Image location fields (local path or external URL)
    private String imageUrl;
    private String imagePublicId;
}