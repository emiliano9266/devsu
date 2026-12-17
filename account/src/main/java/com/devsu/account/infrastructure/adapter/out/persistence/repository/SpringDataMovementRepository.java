package com.devsu.account.infrastructure.adapter.out.persistence.repository;

import com.devsu.account.infrastructure.adapter.out.persistence.entity.MovementEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface SpringDataMovementRepository extends JpaRepository<MovementEntity, Long> {
    @Override
    @EntityGraph(attributePaths = "account")
    Optional<MovementEntity> findById(Long id);

    @Override
    @EntityGraph(attributePaths = "account")
    Page<MovementEntity> findAll(Pageable pageable);

    @EntityGraph(attributePaths = "account")
    Page<MovementEntity> findByAccountAccountNumber(String accountNumber, Pageable pageable);

    @EntityGraph(attributePaths = "account")
    Optional<MovementEntity> findFirstByAccountIdOrderByDateDescIdDesc(Long accountId);

    @Query("""
            select m from MovementEntity m join fetch m.account a
            where a.id in :accountIds and m.date >= :from and m.date < :to
            order by m.date, m.id
            """)
    List<MovementEntity> findStatementMovements(@Param("accountIds") Collection<Long> accountIds,
                                                @Param("from") LocalDateTime from,
                                                @Param("to") LocalDateTime to);
}
