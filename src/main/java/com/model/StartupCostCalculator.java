package com.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "startup_costs")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StartupCostCalculator {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    // Fixed Costs
    private double registrationLegal;
    private double brandingMarketing;
    private double equipmentSoftware;
    private double officeSetup;

    // Monthly Operating Costs (First 6 months)
    private double monthlyRent;
    private double monthlySalaries;
    private double monthlyMarketing;
    private double monthlyMisc;

    private double totalEstimated;
    private LocalDateTime updatedAt;

    @PrePersist @PreUpdate
    protected void onUpdate() {
        totalEstimated = (registrationLegal + brandingMarketing + equipmentSoftware + officeSetup) + 
                         ((monthlyRent + monthlySalaries + monthlyMarketing + monthlyMisc) * 6);
        updatedAt = LocalDateTime.now();
    }
}
