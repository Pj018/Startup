package com.repository;

import com.model.LegalService;
import com.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface LegalServiceRepository extends JpaRepository<LegalService, Long> {
    List<LegalService> findByUser(User user);
    List<LegalService> findByUserId(Long userId);
    List<LegalService> findByStatus(LegalService.Status status);
    List<LegalService> findAllByOrderByCreatedAtDesc();
}
