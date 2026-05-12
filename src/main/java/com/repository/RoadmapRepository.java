package com.repository;

import com.model.Roadmap;
import com.model.StartupProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface RoadmapRepository extends JpaRepository<Roadmap, Long> {
    List<Roadmap> findByStartupProfile(StartupProfile startupProfile);
    List<Roadmap> findByStartupProfileId(Long profileId);
}
