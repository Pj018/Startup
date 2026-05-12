package com.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "startup_profiles")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StartupProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @NotBlank(message = "Startup name is required")
    @Column(nullable = false)
    private String startupName;

    @NotBlank(message = "Industry is required")
    private String industry;

    @NotBlank(message = "Stage is required")
    private String stage; // IDEA, MVP, EARLY, GROWTH, SCALE

    @Column(columnDefinition = "TEXT")
    private String description;

    private String website;
    private String location;
    private LocalDate foundedDate;
    private String teamSize;
    private String fundingStatus;

    @Column(updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
