package com.example.photoworkflow.controller;

import com.example.photoworkflow.model.Photo;
import com.example.photoworkflow.service.PhotoService;
import com.example.photoworkflow.repository.PhotoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

@Controller
public class PhotoController {

    @Autowired
    private PhotoService photoService;

    @Autowired
    private PhotoRepository photoRepository;

    private final String UPLOAD_DIR = "D:/Pictures/Sony/Photo Contest/";

    @GetMapping("/")
    public String viewGallery(@RequestParam(required = false) String category, Model model) {
        // 1. Sync local folder (Scanning)
        File folder = new File(UPLOAD_DIR);
        if (folder.exists() && folder.isDirectory()) {
            File[] files = folder.listFiles();
            if (files != null) {
                for (File file : files) {
                    if (!file.isDirectory() && (file.getName().toLowerCase().endsWith(".jpg") ||
                            file.getName().toLowerCase().endsWith(".png"))) {

                        // ONLY scan if the photo is NOT already in the database
                        // This prevents overwriting your "Street" or "Wildlife" categories with "General"
                        if (photoRepository.findByFileName(file.getName()).isEmpty()) {
                            photoService.scanAndSavePhoto(file, "General");
                        }
                    }
                }
            }
        }

        // 2. Filter Logic
        List<Photo> photos;
        if (category != null && !category.isEmpty()) {
            photos = photoRepository.findByCategory(category);
        } else {
            photos = photoRepository.findAll();
        }

        model.addAttribute("photos", photos);
        return "gallery";
    }
    @PostMapping("/upload")
    public String uploadPhoto(@RequestParam("file") MultipartFile file,
                              @RequestParam("categoryName") String categoryName) { // Change to String
        if (!file.isEmpty()) {
            try {
                File destFile = new File(UPLOAD_DIR + file.getOriginalFilename());
                file.transferTo(destFile);

                // Pass the String directly to the service
                photoService.scanAndSavePhoto(destFile, categoryName);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        return "redirect:/";
    }

    @PostMapping("/edit/{id}")
    public String updateTitle(@PathVariable Long id, @RequestParam("title") String title) {
        Photo photo = photoRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Invalid photo Id:" + id));
        photo.setTitle(title);
        photoRepository.save(photo);
        return "redirect:/";
    }

    @GetMapping("/delete/{id}")
    public String deletePhoto(@PathVariable Long id) {
        Photo photo = photoRepository.findById(id).orElse(null);
        if (photo != null) {
            try {
                Path filePath = Paths.get(UPLOAD_DIR + photo.getFileName());
                Files.deleteIfExists(filePath);
                photoRepository.delete(photo);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        return "redirect:/";
    }
}