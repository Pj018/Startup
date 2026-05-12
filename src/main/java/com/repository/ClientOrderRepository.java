package com.repository;

import com.model.ClientOrder;
import com.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ClientOrderRepository extends JpaRepository<ClientOrder, Long> {
    List<ClientOrder> findByFounder(User founder);
    List<ClientOrder> findByVendor(User vendor);
    List<ClientOrder> findByFounderId(Long founderId);
    List<ClientOrder> findByVendorId(Long vendorId);
    long countByVendorAndStatus(User vendor, ClientOrder.Status status);
}
