package com.repository;

import com.model.StartupProfile;
import com.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface StartupProfileRepository extends JpaRepository<StartupProfile, Long> {
    Optional<StartupProfile> findByUser(User user);
    Optional<StartupProfile> findByUserId(Long userId);
    boolean existsByUser(User user);
}
