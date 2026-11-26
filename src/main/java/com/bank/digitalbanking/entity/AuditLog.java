package com.bank.digitalbanking.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class AuditLog {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String actor;
    private String action;
    @Column(length = 1000) private String details;
    @Builder.Default private LocalDateTime timestamp = LocalDateTime.now();
}
