package com.devsu.account.infrastructure.adapter.out.persistence.repository;

import com.devsu.account.infrastructure.adapter.out.persistence.entity.AccountEntity;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface SpringDataAccountRepository extends JpaRepository<AccountEntity, Long> {
    Optional<AccountEntity> findByAccountNumber(String accountNumber);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select a from AccountEntity a where a.accountNumber = :accountNumber")
    Optional<AccountEntity> findForUpdate(@Param("accountNumber") String accountNumber);

    Page<AccountEntity> findByCustomerId(String customerId, Pageable pageable);

    List<AccountEntity> findByCustomerIdOrderByAccountNumber(String customerId);

    boolean existsByAccountNumber(String accountNumber);
}
