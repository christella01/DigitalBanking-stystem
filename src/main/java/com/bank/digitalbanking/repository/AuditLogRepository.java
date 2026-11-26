package com.bank.digitalbanking.repository;

import com.bank.digitalbanking.entity.AuditLog;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {
}
