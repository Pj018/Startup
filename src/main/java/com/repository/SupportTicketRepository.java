package com.repository;

import com.model.SupportTicket;
import com.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface SupportTicketRepository extends JpaRepository<SupportTicket, Long> {
    List<SupportTicket> findByUser(User user);
    List<SupportTicket> findByUserId(Long userId);
    List<SupportTicket> findByStatus(SupportTicket.Status status);
    List<SupportTicket> findAllByOrderByCreatedAtDesc();
    long countByStatus(SupportTicket.Status status);
}
