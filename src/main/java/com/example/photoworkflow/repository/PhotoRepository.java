package com.example.photoworkflow.repository;

import com.example.photoworkflow.model.Photo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

public interface PhotoRepository extends JpaRepository<Photo, Long> {

    // ── Ordered queries (used by gallery and admin views) ─────────────────────

    /** All photos sorted by displayOrder ascending (nulls / zeros first). */
    List<Photo> findAllByOrderByDisplayOrderAsc();

    /** Photos in a specific category, sorted by displayOrder. */
    List<Photo> findByCategoryOrderByDisplayOrderAsc(String category);

    // ── Legacy unordered queries (kept for backwards-compat with tests) ────────

    List<Photo> findByCategory(String category);

    // ── Bulk display-order update (used by reorder API) ───────────────────────

    @Modifying
    @Query("UPDATE Photo p SET p.displayOrder = :displayOrder WHERE p.id = :id")
    void updateDisplayOrder(@Param("id") Long id, @Param("displayOrder") int displayOrder);

    // ── Count (used when assigning displayOrder to a newly uploaded photo) ────

    // count() is provided by JpaRepository
}
