package com.repository;

import com.model.ServiceListing;
import com.model.VendorProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ServiceListingRepository extends JpaRepository<ServiceListing, Long> {
    List<ServiceListing> findByVendorProfile(VendorProfile vendorProfile);
    List<ServiceListing> findByVendorProfileId(Long vendorProfileId);
    List<ServiceListing> findByActiveTrue();
    List<ServiceListing> findByCategory(String category);
}
