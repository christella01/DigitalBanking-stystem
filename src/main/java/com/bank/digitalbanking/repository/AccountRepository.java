package com.bank.digitalbanking.repository;

import com.bank.digitalbanking.entity.Account;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface AccountRepository extends JpaRepository<Account, Long> {
}
