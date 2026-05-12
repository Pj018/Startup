package com.repository;

import com.model.Review;
import com.model.User;
import com.model.VendorProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;
import java.util.Set;

public interface ReviewRepository extends JpaRepository<Review, Long> {
    List<Review> findByVendorProfile(VendorProfile vendorProfile);
    List<Review> findByVendorProfileId(Long vendorProfileId);

    @Query("SELECT AVG(r.rating) FROM Review r WHERE r.vendorProfile = ?1")
    Double getAverageRatingByVendor(VendorProfile vendorProfile);

    @Query("SELECT r.clientOrder.id FROM Review r WHERE r.reviewer = ?1 AND r.clientOrder IS NOT NULL")
    Set<Long> getReviewedOrderIdsByFounder(User reviewer);
}
