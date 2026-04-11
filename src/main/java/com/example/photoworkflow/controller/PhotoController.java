package com.example.photoworkflow.controller;

import com.example.photoworkflow.model.Photo;
import com.example.photoworkflow.repository.PhotoRepository;
import com.example.photoworkflow.service.CloudinaryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;  
import org.springframework.http.ResponseEntity;
import org.springframework.http.MediaType;
import com.drew.imaging.ImageMetadataReader;
import com.drew.metadata.Metadata;
import com.drew.metadata.exif.ExifSubIFDDirectory;
import java.io.ByteArrayInputStream;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Controller
public class PhotoController {

    private final PhotoRepository photoRepository;
    private final CloudinaryService cloudinaryService;

    public PhotoController(PhotoRepository photoRepository, CloudinaryService cloudinaryService) {
        this.photoRepository = photoRepository;
        this.cloudinaryService = cloudinaryService;
    }

    @GetMapping("/photo/{id}")
    public ResponseEntity<Void> getPhoto(@PathVariable Long id) {
        Optional<Photo> photoOpt = photoRepository.findById(id);
        if (photoOpt.isPresent()) {
            return ResponseEntity.status(HttpStatus.FOUND)
                    .header("Location", photoOpt.get().getCloudinaryUrl())
                    .build();
        } else {
            return ResponseEntity.notFound().build();
        }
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
        
        // Return JSON of photo IDs and basic info (without image data)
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
                json.append("\"dateTaken\":\"").append(escapeJson(photo.get("dateTaken") != null ? photo.get("dateTaken").toString() : "")).append("\"");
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
    public String uploadPhoto(@RequestParam("file") MultipartFile file, @RequestParam("categoryName") String categoryName) {
        if (!file.isEmpty()) {
            try {
                // Extract EXIF data first
                byte[] imageBytes = file.getBytes();
                Photo photo = new Photo();
                photo.setFileName(file.getOriginalFilename());
                photo.setCategory(categoryName);
                photo.setAperture("N/A");
                photo.setShutterSpeed("N/A");
                photo.setIso(0);
                photo.setFocalLength("N/A");
                photo.setDateTaken("N/A");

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
                } catch (Throwable e) {
                    System.err.println("Warning: Could not extract EXIF from " + file.getOriginalFilename() + ": " + e.getMessage());
                    // Continue with defaults - don't crash
                }

                // Upload to Cloudinary
                Map<String, Object> uploadResult = cloudinaryService.uploadImage(file, categoryName);
                photo.setCloudinaryUrl((String) uploadResult.get("url"));
                photo.setCloudinaryPublicId((String) uploadResult.get("public_id"));

                photoRepository.save(photo);
            } catch (Exception e) {
                System.err.println("Error uploading photo: " + e.getMessage());
                e.printStackTrace();
            }
        }
        return "redirect:/";
    }

    @PostMapping("/edit/{id}")
    public String updateTitle(@PathVariable Long id, @RequestParam("title") String title) {
        Photo photo = photoRepository.findById(id).orElseThrow();
        photo.setTitle(title);
        photoRepository.save(photo);
        return "redirect:/";
    }

    @GetMapping("/delete/{id}")
    public String deletePhoto(@PathVariable Long id) {
        Photo photo = photoRepository.findById(id).orElse(null);
        if (photo != null && photo.getCloudinaryPublicId() != null) {
            try {
                cloudinaryService.deleteImage(photo.getCloudinaryPublicId());
            } catch (Exception e) {
                System.err.println("Warning: Could not delete image from Cloudinary: " + e.getMessage());
                // Continue with database deletion even if Cloudinary deletion fails
            }
        }
        photoRepository.deleteById(id);
        return "redirect:/";
    }
}