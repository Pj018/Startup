package com.repository;

import com.model.Bookmark;
import com.model.LearningResource;
import com.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface BookmarkRepository extends JpaRepository<Bookmark, Long> {
    List<Bookmark> findByUser(User user);
    List<Bookmark> findByUserId(Long userId);
    Optional<Bookmark> findByUserAndLearningResource(User user, LearningResource resource);
    boolean existsByUserAndLearningResource(User user, LearningResource resource);
}
