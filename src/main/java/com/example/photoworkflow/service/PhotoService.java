package com.example.photoworkflow.service;

import com.drew.imaging.ImageMetadataReader;
import com.drew.metadata.Metadata;
import com.drew.metadata.exif.ExifSubIFDDirectory;
import com.example.photoworkflow.model.Photo;
import com.example.photoworkflow.repository.PhotoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.io.File;
import java.util.Optional; // Added this

@Service
public class PhotoService {

    @Autowired
    private PhotoRepository photoRepository;

    public void scanAndSavePhoto(File file) {
        // 1. DUPLICATE CHECK: Check if the file name already exists in the DB
        Optional<Photo> existingPhoto = photoRepository.findByFileName(file.getName());

        // If it exists, stop here and don't save again
        if (existingPhoto.isPresent()) {
            return;
        }

        // 2. NEW PHOTO: If we got here, it's a new file
        Photo photo = new Photo();
        photo.setFileName(file.getName());
        photo.setFilePath(file.getAbsolutePath());

        try {
            Metadata metadata = ImageMetadataReader.readMetadata(file);
            ExifSubIFDDirectory directory = metadata.getFirstDirectoryOfType(ExifSubIFDDirectory.class);

            if (directory != null) {
                // We use getDescription instead of getString to get pretty values like "f/2.8"
                photo.setAperture(directory.getDescription(ExifSubIFDDirectory.TAG_FNUMBER));
                photo.setShutterSpeed(directory.getDescription(ExifSubIFDDirectory.TAG_EXPOSURE_TIME));
                photo.setIso(directory.getInteger(ExifSubIFDDirectory.TAG_ISO_EQUIVALENT));
                photo.setFocalLength(directory.getDescription(ExifSubIFDDirectory.TAG_FOCAL_LENGTH));
            } else {
                // Handle photos with NO metadata (like Messenger photos)
                setDefaultMetadata(photo);
            }
        } catch (Exception e) {
            System.err.println("Could not extract EXIF for " + file.getName());
            setDefaultMetadata(photo);
        }

        photoRepository.save(photo);
    }

    // Helper method to fill in blanks for Messenger/Metadata-less photos
    private void setDefaultMetadata(Photo photo) {
        photo.setAperture("N/A");
        photo.setShutterSpeed("N/A");
        photo.setIso(0);
        photo.setFocalLength("N/A");
    }
}