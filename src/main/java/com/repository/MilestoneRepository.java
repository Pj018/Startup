package com.repository;

import com.model.Milestone;
import com.model.StartupProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface MilestoneRepository extends JpaRepository<Milestone, Long> {
    List<Milestone> findByStartupProfile(StartupProfile startupProfile);
    List<Milestone> findByStartupProfileId(Long profileId);
    long countByStartupProfileAndStatus(StartupProfile profile, Milestone.Status status);
}
