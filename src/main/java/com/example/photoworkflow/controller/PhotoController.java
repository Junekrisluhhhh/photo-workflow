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

@Controller
public class PhotoController {

    @Autowired
    private PhotoService photoService;

    @Autowired
    private PhotoRepository photoRepository;

    private final String UPLOAD_DIR = "D:/Pictures/Sony/Photo Contest/";

    @GetMapping("/")
    public String viewGallery(Model model) {
        // Automatically sync the folder with the DB on load
        File folder = new File(UPLOAD_DIR);
        if (folder.exists() && folder.isDirectory()) {
            File[] files = folder.listFiles();
            if (files != null) {
                for (File file : files) {
                    if (!file.isDirectory() && (file.getName().toLowerCase().endsWith(".jpg") ||
                            file.getName().toLowerCase().endsWith(".png"))) {
                        photoService.scanAndSavePhoto(file);
                    }
                }
            }
        }
        model.addAttribute("photos", photoRepository.findAll());
        return "gallery";
    }

    @PostMapping("/upload")
    public String uploadPhoto(@RequestParam("file") MultipartFile file) {
        if (!file.isEmpty()) {
            try {
                File destFile = new File(UPLOAD_DIR + file.getOriginalFilename());
                file.transferTo(destFile);
                photoService.scanAndSavePhoto(destFile);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        return "redirect:/";
    }

    // --- NEW: EDIT TITLE ---
    @PostMapping("/edit/{id}")
    public String updateTitle(@PathVariable Long id, @RequestParam("title") String title) {
        Photo photo = photoRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Invalid photo Id:" + id));
        photo.setTitle(title); // Ensure you added 'private String title' to your Photo.java model
        photoRepository.save(photo);
        return "redirect:/";
    }

    // --- NEW: DELETE PHOTO ---
    @GetMapping("/delete/{id}")
    public String deletePhoto(@PathVariable Long id) {
        Photo photo = photoRepository.findById(id).orElse(null);
        if (photo != null) {
            try {
                // 1. Delete the physical file from the D: drive
                Path filePath = Paths.get(UPLOAD_DIR + photo.getFileName());
                Files.deleteIfExists(filePath);

                // 2. Delete the entry from the database
                photoRepository.delete(photo);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        return "redirect:/";
    }
}