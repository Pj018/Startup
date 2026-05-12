package com.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "learning_resources")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LearningResource {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;
    private String category; // STARTUP_BASICS, FINANCE, MARKETING, LEGAL, BUSINESS_PLANNING
    private String contentType; // ARTICLE, VIDEO, TEMPLATE, GUIDE
    private String url;
    private String thumbnailUrl;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Builder.Default
    private boolean featured = false;

    @Column(updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
