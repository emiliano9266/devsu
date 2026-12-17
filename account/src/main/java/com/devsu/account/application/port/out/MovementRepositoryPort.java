package com.devsu.account.application.port.out;

import com.devsu.account.domain.model.Movement;
import com.devsu.account.domain.model.PageResult;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface MovementRepositoryPort {
    Movement save(Movement movement);

    Optional<Movement> findById(Long id);

    Optional<Movement> findLastByAccountId(Long accountId);

    PageResult<Movement> findAll(String accountNumber, int page, int size);

    List<Movement> findByAccountIdsAndDate(Collection<Long> accountIds, LocalDateTime from, LocalDateTime to);
}
