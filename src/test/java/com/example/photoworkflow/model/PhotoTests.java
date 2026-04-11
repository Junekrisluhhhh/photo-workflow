package com.example.photoworkflow.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PhotoTests {

    @Test
    void testPhotoCreation() {
        // ARRANGE & ACT: Create a new photo
        Photo photo = new Photo();
        photo.setId(1L);
        photo.setTitle("My Beautiful Photo");
        photo.setFileName("beautiful.jpg");
        photo.setCategory("Landscape");
        photo.setAperture("f/4.0");
        photo.setShutterSpeed("1/125");
        photo.setIso(400);
        photo.setFocalLength("35mm");
        photo.setDateTaken("2024:04:11 14:30:45");

        // ASSERT: Verify all properties are set correctly
        assertEquals(1L, photo.getId());
        assertEquals("My Beautiful Photo", photo.getTitle());
        assertEquals("beautiful.jpg", photo.getFileName());
        assertEquals("Landscape", photo.getCategory());
        assertEquals("f/4.0", photo.getAperture());
        assertEquals("1/125", photo.getShutterSpeed());
        assertEquals(400, photo.getIso());
        assertEquals("35mm", photo.getFocalLength());
        assertEquals("2024:04:11 14:30:45", photo.getDateTaken());
    }

    @Test
    void testPhotoWithCloudinaryData() {
        // ARRANGE & ACT: Create a photo with Cloudinary data
        Photo photo = new Photo();
        String cloudinaryUrl = "https://res.cloudinary.com/test/image/upload/v1234567890/photo-workflow/Street/test.jpg";
        String publicId = "photo-workflow/Street/test_1234567890_test.jpg";
        photo.setCloudinaryUrl(cloudinaryUrl);
        photo.setCloudinaryPublicId(publicId);

        // ASSERT: Verify Cloudinary data is stored correctly
        assertNotNull(photo.getCloudinaryUrl());
        assertNotNull(photo.getCloudinaryPublicId());
        assertEquals(cloudinaryUrl, photo.getCloudinaryUrl());
        assertEquals(publicId, photo.getCloudinaryPublicId());
    }

    @Test
    void testPhotoWithNullTitle() {
        // ARRANGE & ACT: Create a photo without title
        Photo photo = new Photo();
        photo.setFileName("untitled.jpg");

        // ASSERT: Verify null title is handled
        assertNull(photo.getTitle());
        assertEquals("untitled.jpg", photo.getFileName());
    }

    @Test
    void testPhotoWithNullCategory() {
        // ARRANGE & ACT: Create a photo without category
        Photo photo = new Photo();
        photo.setFileName("uncategorized.jpg");

        // ASSERT: Verify null category is handled
        assertNull(photo.getCategory());
    }

    @Test
    void testPhotoEquality() {
        // ARRANGE: Create two identical photos with same ID
        Photo photo1 = new Photo();
        photo1.setId(1L);
        photo1.setTitle("Photo One");

        Photo photo2 = new Photo();
        photo2.setId(1L);
        photo2.setTitle("Photo One");

        // ASSERT: Verify photos with same data are equal
        assertEquals(photo1.getId(), photo2.getId());
        assertEquals(photo1.getTitle(), photo2.getTitle());
    }

    @Test
    void testPhotoDefaultValues() {
        // ARRANGE & ACT: Create a photo with minimal data
        Photo photo = new Photo();
        photo.setFileName("test.jpg");

        // ASSERT: Verify default values (null for most fields)
        assertNull(photo.getId());
        assertNull(photo.getTitle());
        assertNull(photo.getCategory());
        assertNull(photo.getAperture());
        assertEquals("test.jpg", photo.getFileName());
    }
}
