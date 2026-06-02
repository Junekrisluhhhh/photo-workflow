package com.example.photoworkflow.config;

import com.example.photoworkflow.model.Photo;
import com.example.photoworkflow.repository.PhotoRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Component
public class DataLoader implements CommandLineRunner {

    private final PhotoRepository photoRepository;

    public DataLoader(PhotoRepository photoRepository) {
        this.photoRepository = photoRepository;
    }

    @Override
    public void run(String... args) throws Exception {
        Path uploadsDir = Paths.get("uploads", "Street");
        Files.createDirectories(uploadsDir);

        Path sample = uploadsDir.resolve("sample.svg");
        if (!Files.exists(sample)) {
            String svg = "<svg xmlns=\"http://www.w3.org/2000/svg\" width=\"800\" height=\"600\">"
                    + "<rect width=\"100%\" height=\"100%\" fill=\"#333\"/>"
                    + "<text x=\"50%\" y=\"50%\" fill=\"#fff\" font-size=\"36\" text-anchor=\"middle\" dominant-baseline=\"middle\">Sample Photo</text>"
                    + "</svg>";
            Files.writeString(sample, svg);
        }

        if (photoRepository.count() == 0) {
            Photo photo = new Photo();
            photo.setFileName("sample.svg");
            photo.setTitle("Sample Photo");
            photo.setCategory("Street");
            photo.setAperture("f/1.8");
            photo.setShutterSpeed("1/100");
            photo.setIso(100);
            photo.setFocalLength("50mm");
            photo.setDateTaken("2026:05:30 12:00:00");
            photo.setImageUrl("/uploads/Street/sample.svg");
            photo.setImagePublicId("local/Street/sample.svg");
            photoRepository.save(photo);
        }
    }
}
