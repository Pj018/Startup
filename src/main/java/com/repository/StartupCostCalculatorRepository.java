package com.repository;

import com.model.StartupCostCalculator;
import com.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface StartupCostCalculatorRepository extends JpaRepository<StartupCostCalculator, Long> {
    Optional<StartupCostCalculator> findByUser(User user);
}
