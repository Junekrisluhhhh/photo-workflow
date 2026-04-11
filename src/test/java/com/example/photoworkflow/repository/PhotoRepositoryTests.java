package com.example.photoworkflow.repository;

import com.example.photoworkflow.model.Photo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class PhotoRepositoryTests {

    @Autowired
    private PhotoRepository photoRepository;

    private Photo streetPhoto;
    private Photo portraitPhoto;

    @BeforeEach
    void setUp() {
        // ARRANGE: Create test photos
        streetPhoto = new Photo();
        streetPhoto.setTitle("Street Scene");
        streetPhoto.setFileName("street.jpg");
        streetPhoto.setCategory("Street");
        streetPhoto.setAperture("f/2.8");
        streetPhoto.setShutterSpeed("1/250");
        streetPhoto.setIso(400);
        streetPhoto.setFocalLength("50mm");
        streetPhoto.setDateTaken("2024:04:11 10:00:00");

        portraitPhoto = new Photo();
        portraitPhoto.setTitle("Portrait");
        portraitPhoto.setFileName("portrait.jpg");
        portraitPhoto.setCategory("Portrait");
        portraitPhoto.setAperture("f/1.8");
        portraitPhoto.setShutterSpeed("1/500");
        portraitPhoto.setIso(200);
        portraitPhoto.setFocalLength("85mm");
        portraitPhoto.setDateTaken("2024:04:11 11:00:00");
    }

    @Test
    void testSaveAndFindPhoto() {
        // ACT: Save a photo
        Photo savedPhoto = photoRepository.save(streetPhoto);

        // ASSERT: Verify photo is saved with auto-generated ID
        assertNotNull(savedPhoto.getId());
        assertEquals("Street Scene", savedPhoto.getTitle());

        // ACT: Find the saved photo
        Optional<Photo> foundPhoto = photoRepository.findById(savedPhoto.getId());

        // ASSERT: Verify photo can be retrieved
        assertTrue(foundPhoto.isPresent());
        assertEquals("Street Scene", foundPhoto.get().getTitle());
        assertEquals("Street", foundPhoto.get().getCategory());
    }

    @Test
    void testFindPhotoByCategoryStreet() {
        // ACT: Save both photos
        photoRepository.save(streetPhoto);
        photoRepository.save(portraitPhoto);

        // ACT: Find all street photos
        List<Photo> streetPhotos = photoRepository.findByCategory("Street");

        // ASSERT: Verify only street photos are returned
        assertEquals(1, streetPhotos.size());
        assertEquals("Street", streetPhotos.get(0).getCategory());
        assertEquals("Street Scene", streetPhotos.get(0).getTitle());
    }

    @Test
    void testFindPhotoByCategoryPortrait() {
        // ACT: Save both photos
        photoRepository.save(streetPhoto);
        photoRepository.save(portraitPhoto);

        // ACT: Find all portrait photos
        List<Photo> portraitPhotos = photoRepository.findByCategory("Portrait");

        // ASSERT: Verify only portrait photos are returned
        assertEquals(1, portraitPhotos.size());
        assertEquals("Portrait", portraitPhotos.get(0).getCategory());
    }

    @Test
    void testFindPhotoByCategoryEmpty() {
        // ACT: Try to find photos in non-existent category
        List<Photo> landscapePhotos = photoRepository.findByCategory("Landscape");

        // ASSERT: Verify empty list is returned
        assertTrue(landscapePhotos.isEmpty());
    }

    @Test
    void testFindAllPhotos() {
        // ACT: Save multiple photos
        photoRepository.save(streetPhoto);
        photoRepository.save(portraitPhoto);

        // ACT: Find all photos
        List<Photo> allPhotos = photoRepository.findAll();

        // ASSERT: Verify all photos are returned
        assertEquals(2, allPhotos.size());
    }

    @Test
    void testUpdatePhoto() {
        // ACT: Save a photo
        Photo saved = photoRepository.save(streetPhoto);
        Long photoId = saved.getId();

        // ACT: Update the photo
        saved.setTitle("Updated Street Scene");
        photoRepository.save(saved);

        // ASSERT: Verify update persisted
        Optional<Photo> updated = photoRepository.findById(photoId);
        assertTrue(updated.isPresent());
        assertEquals("Updated Street Scene", updated.get().getTitle());
    }

    @Test
    void testDeletePhoto() {
        // ACT: Save a photo
        Photo saved = photoRepository.save(streetPhoto);
        Long photoId = saved.getId();

        // ACT: Delete the photo
        photoRepository.deleteById(photoId);

        // ASSERT: Verify photo is deleted
        Optional<Photo> notFound = photoRepository.findById(photoId);
        assertFalse(notFound.isPresent());
    }

    @Test
    void testPhotoWithCloudinaryData() {
        // ARRANGE: Create photo with Cloudinary data
        String cloudinaryUrl = "https://res.cloudinary.com/test/image/upload/v1234567890/photo-workflow/Street/test.jpg";
        String publicId = "photo-workflow/Street/test_1234567890_test.jpg";
        streetPhoto.setCloudinaryUrl(cloudinaryUrl);
        streetPhoto.setCloudinaryPublicId(publicId);

        // ACT: Save and retrieve
        Photo saved = photoRepository.save(streetPhoto);
        Optional<Photo> retrieved = photoRepository.findById(saved.getId());

        // ASSERT: Verify Cloudinary data is persisted
        assertTrue(retrieved.isPresent());
        assertEquals(cloudinaryUrl, retrieved.get().getCloudinaryUrl());
        assertEquals(publicId, retrieved.get().getCloudinaryPublicId());
    }
}
