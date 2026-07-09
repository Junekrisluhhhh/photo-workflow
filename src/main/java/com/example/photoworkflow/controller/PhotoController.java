package com.example.photoworkflow.controller;

import com.example.photoworkflow.model.Photo;
import com.example.photoworkflow.repository.PhotoRepository;
import com.example.photoworkflow.service.ImageStorageService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.http.ResponseEntity;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import com.drew.imaging.ImageMetadataReader;
import com.drew.metadata.Metadata;
import com.drew.metadata.exif.ExifSubIFDDirectory;
import java.io.ByteArrayInputStream;
import java.net.MalformedURLException;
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
                    if (contentType == null) {
                        contentType = "application/octet-stream";
                    }
                    return ResponseEntity.ok()
                            .header(HttpHeaders.CONTENT_TYPE, contentType)
                            .body(resource);
                } catch (java.io.IOException e) {
                    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
                }
            }
        }

        return ResponseEntity.status(HttpStatus.FOUND)
                .header(HttpHeaders.LOCATION, imageUrl)
                .build();
    }

    @GetMapping("/")
    public String viewGallery(@RequestParam(required = false) String category, Model model) {
        List<Photo> photos = (category != null && !category.isEmpty())
                ? photoRepository.findByCategory(category)
                : photoRepository.findAll();

        model.addAttribute("photos", photos);
        model.addAttribute("category", category);
        return "gallery";
    }

    @GetMapping("/api/photos")
    public ResponseEntity<String> getPhotosJson(@RequestParam(required = false) String category,
                                                 @RequestParam(defaultValue = "0") int page) {
        int pageSize = 6;
        int skip = page * pageSize;

        List<Photo> photos = (category != null && !category.isEmpty())
                ? photoRepository.findByCategory(category)
                : photoRepository.findAll();

        List<Map<String, Object>> photoData = photos.stream()
                .skip(skip)
                .limit(pageSize)
                .map(p -> {
                    Map<String, Object> map = new java.util.HashMap<>();
                    map.put("id", p.getId());
                    map.put("fileName", p.getFileName());
                    map.put("title", p.getTitle());
                    map.put("category", p.getCategory());
                    map.put("aperture", p.getAperture());
                    map.put("shutterSpeed", p.getShutterSpeed());
                    map.put("iso", p.getIso());
                    map.put("focalLength", p.getFocalLength());
                    map.put("dateTaken", p.getDateTaken());
                    map.put("cameraModel", p.getCameraModel());
                    map.put("lensModel", p.getLensModel());
                    return map;
                })
                .toList();

        try {
            StringBuilder json = new StringBuilder("[");
            for (int i = 0; i < photoData.size(); i++) {
                Map<String, Object> photo = photoData.get(i);
                json.append("{");
                json.append("\"id\":").append(photo.get("id")).append(",");
                json.append("\"fileName\":\"").append(escapeJson(photo.get("fileName").toString())).append("\",");
                json.append("\"title\":\"").append(escapeJson(photo.get("title") != null ? photo.get("title").toString() : "")).append("\",");
                json.append("\"category\":\"").append(escapeJson(photo.get("category") != null ? photo.get("category").toString() : "")).append("\",");
                json.append("\"aperture\":\"").append(escapeJson(photo.get("aperture").toString())).append("\",");
                json.append("\"shutterSpeed\":\"").append(escapeJson(photo.get("shutterSpeed").toString())).append("\",");
                json.append("\"iso\":").append(photo.get("iso")).append(",");
                json.append("\"focalLength\":\"").append(escapeJson(photo.get("focalLength") != null ? photo.get("focalLength").toString() : "")).append("\",");
                json.append("\"dateTaken\":\"").append(escapeJson(photo.get("dateTaken") != null ? photo.get("dateTaken").toString() : "")).append("\",");
                json.append("\"cameraModel\":\"").append(escapeJson(photo.get("cameraModel") != null ? photo.get("cameraModel").toString() : "")).append("\",");
                json.append("\"lensModel\":\"").append(escapeJson(photo.get("lensModel") != null ? photo.get("lensModel").toString() : "")).append("\"");
                json.append("}");
                if (i < photoData.size() - 1) json.append(",");
            }
            json.append("]");
            return ResponseEntity.ok().header("Content-Type", "application/json").body(json.toString());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    private String escapeJson(String str) {
        if (str == null) return "";
        return str.replace("\\", "\\\\")
                  .replace("\"", "\\\"")
                  .replace("\n", "\\n")
                  .replace("\r", "\\r")
                  .replace("\t", "\\t");
    }

    @PostMapping("/upload")
    public String uploadPhoto(@RequestParam("file") MultipartFile file,
                              @RequestParam("categoryName") String categoryName,
                              RedirectAttributes redirectAttributes) {
        if (!file.isEmpty()) {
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

                try {
                    Metadata metadata = ImageMetadataReader.readMetadata(new ByteArrayInputStream(imageBytes));
                    ExifSubIFDDirectory directory = metadata.getFirstDirectoryOfType(ExifSubIFDDirectory.class);
                    if (directory != null) {
                        String aperture = directory.getDescription(ExifSubIFDDirectory.TAG_FNUMBER);
                        if (aperture != null) photo.setAperture(aperture);

                        String shutter = directory.getDescription(ExifSubIFDDirectory.TAG_EXPOSURE_TIME);
                        if (shutter != null) photo.setShutterSpeed(shutter);

                        Integer iso = directory.getInteger(ExifSubIFDDirectory.TAG_ISO_EQUIVALENT);
                        if (iso != null) photo.setIso(iso);

                        String focal = directory.getDescription(ExifSubIFDDirectory.TAG_FOCAL_LENGTH);
                        if (focal != null) photo.setFocalLength(focal);

                        String dateTaken = directory.getDescription(ExifSubIFDDirectory.TAG_DATETIME_ORIGINAL);
                        if (dateTaken != null) photo.setDateTaken(dateTaken);
                    }
                    // Extract camera make/model and lens from IFD0 / ExifSubIFD
                    com.drew.metadata.exif.ExifIFD0Directory ifd0 = metadata.getFirstDirectoryOfType(com.drew.metadata.exif.ExifIFD0Directory.class);
                    if (ifd0 != null) {
                        String make = ifd0.getDescription(com.drew.metadata.exif.ExifIFD0Directory.TAG_MAKE);
                        String model = ifd0.getDescription(com.drew.metadata.exif.ExifIFD0Directory.TAG_MODEL);
                        if (make != null && model != null) photo.setCameraModel(make.trim() + " " + model.trim());
                        else if (model != null) photo.setCameraModel(model.trim());
                    }
                    if (directory != null) {
                        String lens = directory.getDescription(ExifSubIFDDirectory.TAG_LENS_MODEL);
                        if (lens != null) photo.setLensModel(lens.trim());
                    }
                } catch (Throwable e) {
                    System.err.println("Warning: Could not extract EXIF from " + file.getOriginalFilename() + ": " + e.getMessage());
                }

                Map<String, Object> uploadResult = imageStorageService.uploadImage(file, categoryName);
                photo.setImageUrl((String) uploadResult.get("url"));
                photo.setImagePublicId((String) uploadResult.get("public_id"));

                photoRepository.save(photo);
                redirectAttributes.addFlashAttribute("toastMsg", "Photo uploaded successfully!");
                redirectAttributes.addFlashAttribute("toastType", "success");
            } catch (Exception e) {
                System.err.println("Error uploading photo: " + e.getMessage());
                e.printStackTrace();
                redirectAttributes.addFlashAttribute("toastMsg", "Upload failed: " + e.getMessage());
                redirectAttributes.addFlashAttribute("toastType", "error");
            }
        } else {
            redirectAttributes.addFlashAttribute("toastMsg", "Please select a file to upload.");
            redirectAttributes.addFlashAttribute("toastType", "error");
        }
        return "redirect:/admin";
    }

    @PostMapping("/edit/{id}")
    public String updatePhoto(@PathVariable Long id,
                              @RequestParam("title") String title,
                              @RequestParam(value = "categoryName", required = false) String categoryName,
                              @RequestParam(value = "description", required = false) String description,
                              RedirectAttributes redirectAttributes) {
        Photo photo = photoRepository.findById(id).orElseThrow();
        photo.setTitle(title);
        if (categoryName != null && !categoryName.isEmpty()) {
            photo.setCategory(categoryName);
        }
        if (description != null) {
            photo.setDescription(description);
        }
        photoRepository.save(photo);
        redirectAttributes.addFlashAttribute("toastMsg", "Photo updated successfully!");
        redirectAttributes.addFlashAttribute("toastType", "success");
        return "redirect:/admin";
    }

    @GetMapping("/delete/{id}")
    public String deletePhoto(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        Photo photo = photoRepository.findById(id).orElse(null);
        if (photo != null && photo.getImagePublicId() != null) {
            try {
                imageStorageService.deleteImage(photo.getImagePublicId());
            } catch (Exception e) {
                System.err.println("Warning: Could not delete image: " + e.getMessage());
            }
        }
        photoRepository.deleteById(id);
        redirectAttributes.addFlashAttribute("toastMsg", "Photo removed from collection.");
        redirectAttributes.addFlashAttribute("toastType", "success");
        return "redirect:/admin";
    }

    @GetMapping("/login")
    public String loginPage(Model model) {
        // Provide a preview image if any photos exist so the login aside can show a sample
        List<Photo> photos = photoRepository.findAll();
        if (!photos.isEmpty()) {
            Photo first = photos.get(0);
            String preview = first.getImageUrl();
            if (preview != null && !preview.isEmpty()) {
                model.addAttribute("previewUrl", preview);
            }
        }
        return "login";
    }

    @GetMapping("/admin")
    public String adminDashboard(Model model) {
        List<Photo> photos = photoRepository.findAll();
        model.addAttribute("photos", photos);
        return "admin";
    }
}