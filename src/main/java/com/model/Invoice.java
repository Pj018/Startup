package com.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "invoices")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Invoice {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @NotBlank(message = "Invoice number is required")
    @Column(unique = true)
    private String invoiceNumber;

    @NotBlank(message = "Client name is required")
    private String clientName;

    private String clientEmail;

    @NotNull(message = "Amount is required")
    @DecimalMin(value = "0.01", message = "Amount must be greater than 0")
    private BigDecimal amount;

    private BigDecimal taxAmount;
    private BigDecimal totalAmount;

    @Column(columnDefinition = "TEXT")
    private String items;

    @Enumerated(EnumType.STRING)
    @Builder.Default
    private Status status = Status.UNPAID;

    private LocalDate dueDate;
    private LocalDate paidDate;

    @Column(updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        if (taxAmount == null) taxAmount = BigDecimal.ZERO;
        if (totalAmount == null) totalAmount = amount.add(taxAmount);
    }

    public enum Status {
        UNPAID, PAID, OVERDUE, CANCELLED
    }
}
