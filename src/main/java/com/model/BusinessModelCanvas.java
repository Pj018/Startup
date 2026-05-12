package com.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "business_model_canvas")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BusinessModelCanvas {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(columnDefinition = "TEXT") private String keyPartners;
    @Column(columnDefinition = "TEXT") private String keyActivities;
    @Column(columnDefinition = "TEXT") private String keyResources;
    @Column(columnDefinition = "TEXT") private String valuePropositions;
    @Column(columnDefinition = "TEXT") private String customerRelationships;
    @Column(columnDefinition = "TEXT") private String channels;
    @Column(columnDefinition = "TEXT") private String customerSegments;
    @Column(columnDefinition = "TEXT") private String costStructure;
    @Column(columnDefinition = "TEXT") private String revenueStreams;

    private LocalDateTime updatedAt;

    @PrePersist @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
