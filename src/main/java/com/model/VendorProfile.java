package com.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.*;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "vendor_profiles")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VendorProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @NotBlank(message = "Business name is required")
    private String businessName;

    @NotBlank(message = "Service category is required")
    private String serviceCategory; // LEGAL, ACCOUNTING, DEVELOPMENT, MARKETING, CONSULTING, DESIGN

    @Column(columnDefinition = "TEXT")
    private String description;

    private String experience;
    private String certifications;
    private String location;
    private String website;

    @Enumerated(EnumType.STRING)
    @Builder.Default
    private VerificationStatus verificationStatus = VerificationStatus.PENDING;

    @Builder.Default
    private double averageRating = 0.0;
    @Builder.Default
    private int totalReviews = 0;

    @OneToMany(mappedBy = "vendorProfile", cascade = CascadeType.ALL)
    private List<ServiceListing> services;

    @Column(updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    public enum VerificationStatus {
        PENDING, VERIFIED, REJECTED
    }
}
