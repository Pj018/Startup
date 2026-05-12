package com.repository;

import com.model.LearningResource;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface LearningResourceRepository extends JpaRepository<LearningResource, Long> {
    List<LearningResource> findByCategory(String category);
    List<LearningResource> findByContentType(String contentType);
    List<LearningResource> findByFeaturedTrue();
    List<LearningResource> findByTitleContainingIgnoreCase(String keyword);
}
