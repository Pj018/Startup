package com.repository;

import com.model.VendorProfile;
import com.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface VendorProfileRepository extends JpaRepository<VendorProfile, Long> {
    Optional<VendorProfile> findByUser(User user);
    Optional<VendorProfile> findByUserId(Long userId);
    List<VendorProfile> findByVerificationStatus(VendorProfile.VerificationStatus status);
    List<VendorProfile> findByServiceCategory(String category);
    List<VendorProfile> findByVerificationStatusAndServiceCategory(VendorProfile.VerificationStatus status, String category);
}
