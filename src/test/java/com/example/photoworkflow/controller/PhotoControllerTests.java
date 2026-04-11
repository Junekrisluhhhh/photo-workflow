package com.example.photoworkflow.controller;

import com.example.photoworkflow.model.Photo;
import com.example.photoworkflow.repository.PhotoRepository;
import com.example.photoworkflow.service.CloudinaryService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.hamcrest.Matchers.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class PhotoControllerTests {

    private MockMvc mockMvc;

    @Mock
    private PhotoRepository photoRepository;

    @Mock
    private CloudinaryService cloudinaryService;

    private Photo testPhoto;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new com.example.photoworkflow.controller.PhotoController(photoRepository, cloudinaryService)).build();

        // Create a sample photo for testing
        testPhoto = new Photo();
        testPhoto.setId(1L);
        testPhoto.setTitle("Test Photo");
        testPhoto.setFileName("test.jpg");
        testPhoto.setCategory("Street");
        testPhoto.setAperture("f/2.8");
        testPhoto.setShutterSpeed("1/500");
        testPhoto.setIso(800);
        testPhoto.setFocalLength("50mm");
        testPhoto.setDateTaken("2024:04:11 14:30:45");
        testPhoto.setCloudinaryUrl("https://res.cloudinary.com/test/image/upload/v1234567890/photo-workflow/Street/test.jpg");
        testPhoto.setCloudinaryPublicId("photo-workflow/Street/test_1234567890_test.jpg");
    }

    @Test
    void testViewGalleryAllPhotos() throws Exception {
        // ARRANGE: Mock the repository to return a list of photos
        List<Photo> photos = Arrays.asList(testPhoto);
        when(photoRepository.findAll()).thenReturn(photos);

        // ACT & ASSERT: Test that gallery loads without category filter
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(view().name("gallery"))
                .andExpect(model().attribute("photos", hasSize(1)))
                .andExpect(model().attribute("category", nullValue()));

        // VERIFY: Confirm repository method was called
        verify(photoRepository, times(1)).findAll();
    }

    @Test
    void testViewGalleryByCategory() throws Exception {
        // ARRANGE: Mock the repository to return photos filtered by category
        List<Photo> streetPhotos = Arrays.asList(testPhoto);
        when(photoRepository.findByCategory("Street")).thenReturn(streetPhotos);

        // ACT & ASSERT: Test that gallery filters by category
        mockMvc.perform(get("/").param("category", "Street"))
                .andExpect(status().isOk())
                .andExpect(view().name("gallery"))
                .andExpect(model().attribute("photos", hasSize(1)))
                .andExpect(model().attribute("category", equalTo("Street")));

        // VERIFY: Confirm the correct filter was applied
        verify(photoRepository, times(1)).findByCategory("Street");
    }

    @Test
    void testGetPhotoImage() throws Exception {
        // ARRANGE: Mock the repository to return a photo with Cloudinary URL
        when(photoRepository.findById(1L)).thenReturn(Optional.of(testPhoto));

        // ACT & ASSERT: Test redirecting to Cloudinary URL
        mockMvc.perform(get("/photo/1"))
                .andExpect(status().isFound())
                .andExpect(header().string("Location", testPhoto.getCloudinaryUrl()));

        // VERIFY: Confirm the repository was queried
        verify(photoRepository, times(1)).findById(1L);
    }

    @Test
    void testGetPhotoImageNotFound() throws Exception {
        // ARRANGE: Mock the repository to return empty for non-existent photo
        when(photoRepository.findById(999L)).thenReturn(Optional.empty());

        // ACT & ASSERT: Test that 404 is returned for missing photo
        mockMvc.perform(get("/photo/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void testUpdatePhotoTitle() throws Exception {
        // ARRANGE: Mock the repository to return and save a photo
        when(photoRepository.findById(1L)).thenReturn(Optional.of(testPhoto));
        when(photoRepository.save(any(Photo.class))).thenReturn(testPhoto);

        // ACT & ASSERT: Test updating photo title
        mockMvc.perform(post("/edit/1")
                .param("title", "Updated Title"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"));

        // VERIFY: Confirm save was called
        verify(photoRepository, times(1)).save(any(Photo.class));
    }

    @Test
    void testDeletePhoto() throws Exception {
        // ACT & ASSERT: Test deleting a photo
        mockMvc.perform(get("/delete/1"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"));

        // VERIFY: Confirm delete was called
        verify(photoRepository, times(1)).deleteById(1L);
    }

    @Test
    void testGetPhotosJsonApi() throws Exception {
        // ARRANGE: Mock the repository to return photos
        List<Photo> photos = Arrays.asList(testPhoto);
        when(photoRepository.findAll()).thenReturn(photos);

        // ACT & ASSERT: Test JSON API endpoint
        mockMvc.perform(get("/api/photos"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id", equalTo(1)))
                .andExpect(jsonPath("$[0].title", equalTo("Test Photo")))
                .andExpect(jsonPath("$[0].category", equalTo("Street")));
    }
}
