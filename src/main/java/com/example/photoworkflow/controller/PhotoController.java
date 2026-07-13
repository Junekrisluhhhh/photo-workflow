package com.example.photoworkflow.controller;

import com.example.photoworkflow.model.Photo;
import com.example.photoworkflow.repository.PhotoRepository;
import com.example.photoworkflow.service.ImageStorageService;
import com.drew.imaging.ImageMetadataReader;
import com.drew.metadata.Metadata;
import com.drew.metadata.exif.ExifIFD0Directory;
import com.drew.metadata.exif.ExifSubIFDDirectory;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.ByteArrayInputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Controller
public class PhotoController {

    private final PhotoRepository photoRepository;
    private final ImageStorageService imageStorageService;

    public PhotoController(PhotoRepository photoRepository, ImageStorageService imageStorageService) {
        this.photoRepository = photoRepository;
        this.imageStorageService = imageStorageService;
    }


    @GetMapping("/photo/{id}")
    public ResponseEntity<Resource> getPhoto(@PathVariable Long id) {
        Optional<Photo> photoOpt = photoRepository.findById(id);
        if (photoOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        Photo photo = photoOpt.get();
        String imageUrl = photo.getImageUrl();
        if (imageUrl == null || imageUrl.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        if (imageUrl.startsWith("/uploads/")) {
            Path filePath = Paths.get(".").resolve(imageUrl.substring(1)).normalize();
            if (Files.exists(filePath) && Files.isReadable(filePath)) {
                try {
                    Resource resource = new UrlResource(filePath.toUri());
                    String contentType = Files.probeContentType(filePath);
                    if (contentType == null) contentType = "application/octet-stream";
                    return ResponseEntity.ok()
                            .header(HttpHeaders.CONTENT_TYPE, contentType)
                            .body(resource);
                } catch (java.io.IOException e) {
                    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
                }
            }
        }

        // External URL — redirect
        return ResponseEntity.status(HttpStatus.FOUND)
                .header(HttpHeaders.LOCATION, imageUrl)
                .build();
    }

    // ── Public gallery ────────────────────────────────────────────────────────

    /**
     * Main portfolio page — always ordered by displayOrder.
     * Optional ?category= filter narrows the shown set.
     */
    @GetMapping("/")
    public String viewGallery(@RequestParam(required = false) String category, Model model) {
        List<Photo> photos = (category != null && !category.isEmpty())
                ? photoRepository.findByCategoryOrderByDisplayOrderAsc(category)
                : photoRepository.findAllByOrderByDisplayOrderAsc();

        model.addAttribute("photos", photos);
        model.addAttribute("category", category);
        return "gallery";
    }

    // ── Login page ────────────────────────────────────────────────────────────

    @GetMapping("/login")
    public String loginPage(Model model) {
        List<Photo> photos = photoRepository.findAllByOrderByDisplayOrderAsc();
        if (!photos.isEmpty()) {
            String preview = photos.get(0).getImageUrl();
            if (preview != null && !preview.isEmpty()) {
                model.addAttribute("previewUrl", preview);
            }
        }
        return "login";
    }

    // ── Admin dashboard ───────────────────────────────────────────────────────

    @GetMapping("/admin")
    public String adminDashboard(Model model) {
        List<Photo> photos = photoRepository.findAllByOrderByDisplayOrderAsc();
        model.addAttribute("photos", photos);
        return "admin";
    }

    // ── Upload ────────────────────────────────────────────────────────────────

    @PostMapping("/upload")
    public String uploadPhoto(@RequestParam("file") MultipartFile file,
                              @RequestParam("categoryName") String categoryName,
                              RedirectAttributes ra) {
        if (file.isEmpty()) {
            ra.addFlashAttribute("toastMsg", "Please select a file to upload.");
            ra.addFlashAttribute("toastType", "error");
            return "redirect:/admin";
        }

        try {
            byte[] imageBytes = file.getBytes();

            Photo photo = new Photo();
            photo.setFileName(file.getOriginalFilename());
            photo.setCategory(categoryName);
            photo.setAperture("N/A");
            photo.setShutterSpeed("N/A");
            photo.setIso(0);
            photo.setFocalLength("N/A");
            photo.setDateTaken("N/A");
            photo.setCameraModel("N/A");
            photo.setLensModel("N/A");

            // Place new photo at end of current list
            photo.setDisplayOrder((int) photoRepository.count());

            // ── EXIF extraction ───────────────────────────────────────────────
            try {
                Metadata metadata = ImageMetadataReader.readMetadata(new ByteArrayInputStream(imageBytes));

                ExifSubIFDDirectory subIFD = metadata.getFirstDirectoryOfType(ExifSubIFDDirectory.class);
                if (subIFD != null) {
                    String ap = subIFD.getDescription(ExifSubIFDDirectory.TAG_FNUMBER);
                    if (ap != null) photo.setAperture(ap);

                    String shutter = subIFD.getDescription(ExifSubIFDDirectory.TAG_EXPOSURE_TIME);
                    if (shutter != null) photo.setShutterSpeed(shutter);

                    Integer iso = subIFD.getInteger(ExifSubIFDDirectory.TAG_ISO_EQUIVALENT);
                    if (iso != null) photo.setIso(iso);

                    String focal = subIFD.getDescription(ExifSubIFDDirectory.TAG_FOCAL_LENGTH);
                    if (focal != null) photo.setFocalLength(focal);

                    String date = subIFD.getDescription(ExifSubIFDDirectory.TAG_DATETIME_ORIGINAL);
                    if (date != null) photo.setDateTaken(date);

                    String lens = subIFD.getDescription(ExifSubIFDDirectory.TAG_LENS_MODEL);
                    if (lens != null) photo.setLensModel(lens.trim());
                }

                ExifIFD0Directory ifd0 = metadata.getFirstDirectoryOfType(ExifIFD0Directory.class);
                if (ifd0 != null) {
                    String make  = ifd0.getDescription(ExifIFD0Directory.TAG_MAKE);
                    String model = ifd0.getDescription(ExifIFD0Directory.TAG_MODEL);
                    if (make != null && model != null) {
                        photo.setCameraModel(make.trim() + " " + model.trim());
                    } else if (model != null) {
                        photo.setCameraModel(model.trim());
                    }
                }
            } catch (Throwable e) {
                System.err.println("Warning: EXIF extraction failed for " + file.getOriginalFilename() + ": " + e.getMessage());
            }

            // ── Save to local uploads directory ───────────────────────────────
            Map<String, Object> result = imageStorageService.uploadImage(file, categoryName);
            photo.setImageUrl((String) result.get("url"));
            photo.setImagePublicId((String) result.get("public_id"));

            photoRepository.save(photo);
            ra.addFlashAttribute("toastMsg", "Photo uploaded successfully.");
            ra.addFlashAttribute("toastType", "success");
        } catch (Exception e) {
            System.err.println("Upload error: " + e.getMessage());
            ra.addFlashAttribute("toastMsg", "Upload failed: " + e.getMessage());
            ra.addFlashAttribute("toastType", "error");
        }

        return "redirect:/admin";
    }

    // ── Edit ──────────────────────────────────────────────────────────────────

    @PostMapping("/edit/{id}")
    public String updatePhoto(@PathVariable Long id,
                              @RequestParam("title") String title,
                              @RequestParam(value = "categoryName", required = false) String categoryName,
                              @RequestParam(value = "description",  required = false) String description,
                              RedirectAttributes ra) {
        Photo photo = photoRepository.findById(id).orElseThrow();
        photo.setTitle(title);
        if (categoryName != null && !categoryName.isEmpty()) photo.setCategory(categoryName);
        if (description  != null)                            photo.setDescription(description);
        photoRepository.save(photo);

        ra.addFlashAttribute("toastMsg",  "Photo updated.");
        ra.addFlashAttribute("toastType", "success");
        return "redirect:/admin";
    }

    // ── Delete ────────────────────────────────────────────────────────────────

    @GetMapping("/delete/{id}")
    public String deletePhoto(@PathVariable Long id, RedirectAttributes ra) {
        photoRepository.findById(id).ifPresent(photo -> {
            try {
                imageStorageService.deleteImage(photo.getImagePublicId());
            } catch (Exception e) {
                System.err.println("Warning: could not delete file for photo " + id + ": " + e.getMessage());
            }
            photoRepository.deleteById(id);
        });

        ra.addFlashAttribute("toastMsg",  "Photo removed.");
        ra.addFlashAttribute("toastType", "success");
        return "redirect:/admin";
    }

    // ── Drag-and-drop reorder API ─────────────────────────────────────────────

    /**
     * Accepts a JSON body: { "ids": [5, 2, 8, 1, ...] }
     * The position in the array becomes the new displayOrder value.
     * Secured to ADMIN role in SecurityConfig.
     */
    @PostMapping("/api/reorder")
    @ResponseBody
    @Transactional
    public ResponseEntity<String> reorderPhotos(@RequestBody Map<String, List<Long>> body) {
        List<Long> ids = body.get("ids");
        if (ids == null || ids.isEmpty()) {
            return ResponseEntity.badRequest().body("{\"error\":\"Missing ids array\"}");
        }

        for (int i = 0; i < ids.size(); i++) {
            final int order = i;
            photoRepository.findById(ids.get(i)).ifPresent(photo -> {
                photo.setDisplayOrder(order);
                photoRepository.save(photo);
            });
        }

        return ResponseEntity.ok("{\"ok\":true,\"updated\":" + ids.size() + "}");
    }

    // ── JSON API (used internally / for future integrations) ─────────────────

    @GetMapping("/api/photos")
    @ResponseBody
    public ResponseEntity<List<Map<String, Object>>> getPhotosJson(
            @RequestParam(required = false) String category,
            @RequestParam(defaultValue = "0") int page) {

        final int PAGE_SIZE = 20;
        List<Photo> photos = (category != null && !category.isEmpty())
                ? photoRepository.findByCategoryOrderByDisplayOrderAsc(category)
                : photoRepository.findAllByOrderByDisplayOrderAsc();

        List<Map<String, Object>> data = photos.stream()
                .skip((long) page * PAGE_SIZE)
                .limit(PAGE_SIZE)
                .map(p -> {
                    Map<String, Object> m = new java.util.LinkedHashMap<>();
                    m.put("id",           p.getId());
                    m.put("title",        p.getTitle());
                    m.put("fileName",     p.getFileName());
                    m.put("category",     p.getCategory());
                    m.put("description",  p.getDescription());
                    m.put("displayOrder", p.getDisplayOrder());
                    m.put("aperture",     p.getAperture());
                    m.put("shutterSpeed", p.getShutterSpeed());
                    m.put("iso",          p.getIso());
                    m.put("focalLength",  p.getFocalLength());
                    m.put("dateTaken",    p.getDateTaken());
                    m.put("cameraModel",  p.getCameraModel());
                    m.put("lensModel",    p.getLensModel());
                    m.put("imageUrl",     p.getImageUrl());
                    return m;
                })
                .toList();

        return ResponseEntity.ok(data);
    }
}
