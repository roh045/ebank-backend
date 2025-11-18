package com.ebank.app.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import com.ebank.app.model.Account;
import java.util.Optional;
import java.util.List;

public interface AccountRepository extends JpaRepository<Account, Long> {

    List<Account> findByUserId(Long userId);

    Optional<Account> findByAccountNumber(String accountNumber);
}

