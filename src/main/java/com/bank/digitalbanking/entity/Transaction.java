package com.bank.digitalbanking.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity @Table(name = "transactions", indexes = {
        @Index(columnList = "createdAt"), @Index(columnList = "source_account_id"),
        @Index(columnList = "destination_account_id")})
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Transaction {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, updatable = false)
    private String reference;

    @Column(unique = true, updatable = false)
    private String idempotencyKey;

    @Enumerated(EnumType.STRING) @Column(nullable = false)
    private TransactionType type;

    @Enumerated(EnumType.STRING) @Column(nullable = false)
    private TransactionStatus status;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal amount;

    @ManyToOne(fetch = FetchType.LAZY) private Account sourceAccount;
    @ManyToOne(fetch = FetchType.LAZY) private Account destinationAccount;

    private String description;
    private String performedBy;

    @Builder.Default private boolean flagged = false;
    @Builder.Default private boolean reviewed = false;
    private String reviewNote;

    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();
}
