package com.repository;

import com.model.Invoice;
import com.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.math.BigDecimal;
import java.util.List;

public interface InvoiceRepository extends JpaRepository<Invoice, Long> {
    List<Invoice> findByUser(User user);
    List<Invoice> findByUserId(Long userId);
    List<Invoice> findByUserAndStatus(User user, Invoice.Status status);

    @Query("SELECT COALESCE(SUM(i.totalAmount), 0) FROM Invoice i WHERE i.user = ?1 AND i.status = 'PAID'")
    BigDecimal getTotalPaidByUser(User user);

    @Query("SELECT COALESCE(SUM(i.totalAmount), 0) FROM Invoice i WHERE i.user = ?1 AND i.status = 'UNPAID'")
    BigDecimal getTotalUnpaidByUser(User user);
}
