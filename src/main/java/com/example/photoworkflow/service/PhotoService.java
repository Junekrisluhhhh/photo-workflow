package com.example.photoworkflow.service;

import com.drew.imaging.ImageMetadataReader;
import com.drew.metadata.Metadata;
import com.drew.metadata.exif.ExifSubIFDDirectory;
import com.example.photoworkflow.model.Photo;
import com.example.photoworkflow.repository.PhotoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.io.File;
import java.util.Optional;

@Service
public class PhotoService {

    @Autowired
    private PhotoRepository photoRepository;

    // UPDATED: Now accepts a String for categoryName
    public void scanAndSavePhoto(File file, String categoryName) {

        Optional<Photo> existingPhoto = photoRepository.findByFileName(file.getName());

        if (existingPhoto.isPresent()) {
            return;
        }

        Photo photo = new Photo();
        photo.setFileName(file.getName());
        photo.setFilePath(file.getAbsolutePath());

        // SAVE CATEGORY: This assigns the photo to Street, Portrait, etc.
        photo.setCategory( categoryName);

        try {
            Metadata metadata = ImageMetadataReader.readMetadata(file);
            ExifSubIFDDirectory directory = metadata.getFirstDirectoryOfType(ExifSubIFDDirectory.class);

            if (directory != null) {
                photo.setAperture(directory.getDescription(ExifSubIFDDirectory.TAG_FNUMBER));
                photo.setShutterSpeed(directory.getDescription(ExifSubIFDDirectory.TAG_EXPOSURE_TIME));
                photo.setIso(directory.getInteger(ExifSubIFDDirectory.TAG_ISO_EQUIVALENT));
                photo.setFocalLength(directory.getDescription(ExifSubIFDDirectory.TAG_FOCAL_LENGTH));
            } else {
                setDefaultMetadata(photo);
            }
        } catch (Exception e) {
            System.err.println("Could not extract EXIF for " + file.getName());
            setDefaultMetadata(photo);
        }

        photoRepository.save(photo);
    }

    private void setDefaultMetadata(Photo photo) {
        photo.setAperture("N/A");
        photo.setShutterSpeed("N/A");
        photo.setIso(0);
        photo.setFocalLength("N/A");
    }
}