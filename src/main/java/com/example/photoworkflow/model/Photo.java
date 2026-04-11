package com.example.photoworkflow.model;

import jakarta.persistence.*;

@Entity
public class Photo {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String title;
    private String fileName;
    private String filePath;
    private String aperture;
    private String shutterSpeed;
    private Integer iso;
    private String focalLength;
    private String dateTaken;

    @Lob
    private byte[] image;

    // --- GETTERS
    public String getFileName() { return fileName; }
    public String getFilePath() { return filePath; }
    public String getAperture() { return aperture; }
    public String getShutterSpeed() { return shutterSpeed; }
    public Integer getIso() { return iso; }
    public String getFocalLength() { return focalLength; }
    public String getDateTaken() { return dateTaken; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public Long getId() {
        return id;
    }

    private String category;

    // Add Getter and Setter
    public String getCategory() {
        return category;
    }
    public void setCategory(String category) {
        this.category = category;
    }
    public void setId(Long id) {
        this.id = id;
    }
    // --- SETTERS
    public void setFileName(String fileName) { this.fileName = fileName; }
    public void setFilePath(String filePath) { this.filePath = filePath; }
    public void setAperture(String aperture) { this.aperture = aperture; }
    public void setShutterSpeed(String shutterSpeed) { this.shutterSpeed = shutterSpeed; }
    public void setIso(Integer iso) { this.iso = iso; }
    public void setFocalLength(String focalLength) { this.focalLength = focalLength; }
    public void setDateTaken(String dateTaken) { this.dateTaken = dateTaken; }

    public byte[] getImage() { return image; }
    public void setImage(byte[] image) { this.image = image; }
}
