package com.service;

import com.model.*;
import com.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
public class RoadmapService {

    @Autowired private RoadmapRepository roadmapRepository;
    @Autowired private RoadmapStepRepository stepRepository;

    public List<Roadmap> findByProfile(StartupProfile profile) {
        return roadmapRepository.findByStartupProfile(profile);
    }

    @Transactional
    public void generateRoadmap(StartupProfile profile) {
        // Create new Roadmap
        Roadmap roadmap = Roadmap.builder()
                .startupProfile(profile)
                .title("Strategic Growth Roadmap: " + profile.getIndustry())
                .description("AI-generated milestones for " + profile.getStage() + " stage.")
                .build();
        roadmapRepository.save(roadmap);

        // Define steps based on industry
        List<Map<String, String>> templateSteps = new ArrayList<>();
        if (profile.getIndustry().equalsIgnoreCase("TECHNOLOGY")) {
            templateSteps.add(createStepData("Market Research", "Identify target users and competitors."));
            templateSteps.add(createStepData("MVP Development", "Build the core functional product."));
            templateSteps.add(createStepData("Seed Funding", "Pitch to angel investors for initial capital."));
        } else {
            templateSteps.add(createStepData("Business Planning", "Draft a comprehensive business model."));
            templateSteps.add(createStepData("Legal Registration", "Complete all industry-specific compliance."));
            templateSteps.add(createStepData("Launch", "Open for business to the public."));
        }

        for (int i = 0; i < templateSteps.size(); i++) {
            Map<String, String> data = templateSteps.get(i);
            RoadmapStep step = RoadmapStep.builder()
                    .roadmap(roadmap)
                    .title(data.get("title"))
                    .description(data.get("description"))
                    .orderIndex(i + 1)
                    .build();
            stepRepository.save(step);
        }
    }

    @Transactional
    public void updateStepStatus(Long stepId, RoadmapStep.Status status) {
        RoadmapStep step = stepRepository.findById(stepId).orElseThrow();
        step.setStatus(status);
        if (status == RoadmapStep.Status.COMPLETED) {
            step.setCompletedAt(java.time.LocalDateTime.now());
        }
        stepRepository.save(step);
    }

    private Map<String, String> createStepData(String title, String description) {
        Map<String, String> map = new HashMap<>();
        map.put("title", title);
        map.put("description", description);
        return map;
    }
}
