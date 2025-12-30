package com.example.photoworkflow.repository;

import com.example.photoworkflow.model.Photo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface PhotoRepository extends JpaRepository<Photo, Long> {
    Optional<Photo> findByFileName(String fileName);

    // Ensure this is exactly as written below
    List<Photo> findByCategory(String category);
}