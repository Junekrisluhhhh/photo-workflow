package com.example.photoworkflow.model;

import jakarta.persistence.*;
import lombok.Data;

/**
 * JPA entity representing a single portfolio photo.
 *
 * Storage: images are saved to disk via ImageStorageService; this entity
 * stores the URL path and a public-ID used for deletion.
 *
 * Ordering: displayOrder controls the sequence shown in the gallery and is
 * updated via the drag-and-drop reorder API (POST /api/reorder).
 */
@Entity
@Data
public class Photo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // ── Display metadata ──────────────────────────────────────────────────────
    private String title;
    private String fileName;
    private String category;

    @Column(length = 1000)
    private String description;

    /** Controls gallery sort order. Lower value = displayed first. */
    @Column(nullable = false, columnDefinition = "INT DEFAULT 0")
    private Integer displayOrder = 0;

    // ── EXIF data (auto-extracted at upload time, not user-editable) ──────────
    private String aperture;
    private String shutterSpeed;
    private Integer iso;
    private String focalLength;
    private String dateTaken;
    private String cameraModel;
    private String lensModel;

    // ── Image storage reference ───────────────────────────────────────────────
    /** Relative URL (/uploads/...) or external URL pointing to the image. */
    private String imageUrl;

    /** Used by ImageStorageService to delete the file when the photo is removed. */
    private String imagePublicId;
}
