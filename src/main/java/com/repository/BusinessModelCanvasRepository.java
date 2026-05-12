package com.repository;

import com.model.BusinessModelCanvas;
import com.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface BusinessModelCanvasRepository extends JpaRepository<BusinessModelCanvas, Long> {
    Optional<BusinessModelCanvas> findByUser(User user);
}
