package com.repository;

import com.model.SwotAnalysis;
import com.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface SwotAnalysisRepository extends JpaRepository<SwotAnalysis, Long> {
    Optional<SwotAnalysis> findByUser(User user);
}
