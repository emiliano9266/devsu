package com.devsu.account.infrastructure.adapter.out.persistence;

import com.devsu.account.application.port.out.MovementRepositoryPort;
import com.devsu.account.domain.exception.ResourceNotFoundException;
import com.devsu.account.domain.model.Movement;
import com.devsu.account.domain.model.PageResult;
import com.devsu.account.infrastructure.adapter.out.persistence.entity.MovementEntity;
import com.devsu.account.infrastructure.adapter.out.persistence.mapper.AccountPersistenceMapper;
import com.devsu.account.infrastructure.adapter.out.persistence.repository.SpringDataAccountRepository;
import com.devsu.account.infrastructure.adapter.out.persistence.repository.SpringDataMovementRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class MovementPersistenceAdapter implements MovementRepositoryPort {
    private final SpringDataMovementRepository repository;
    private final SpringDataAccountRepository accountRepository;
    private final AccountPersistenceMapper mapper;

    @Override
    public Movement save(Movement movement) {
        MovementEntity entity = movement.getId() == null
                ? new MovementEntity()
                : repository.findById(movement.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Movimiento", movement.getId()));
        var account = accountRepository.getReferenceById(movement.getAccountId());
        return mapper.toDomain(repository.save(mapper.copyToEntity(movement, entity, account)));
    }

    @Override
    public Optional<Movement> findById(Long id) {
        return repository.findById(id).map(mapper::toDomain);
    }

    @Override
    public Optional<Movement> findLastByAccountId(Long accountId) {
        return repository.findFirstByAccountIdOrderByDateDescIdDesc(accountId).map(mapper::toDomain);
    }

    @Override
    public PageResult<Movement> findAll(String accountNumber, int page, int size) {
        var pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "date", "id"));
        var result = accountNumber == null ? repository.findAll(pageable)
                : repository.findByAccountAccountNumber(accountNumber, pageable);
        return mapper.toPageResult(result, mapper::toDomain);
    }

    @Override
    public List<Movement> findByAccountIdsAndDate(Collection<Long> accountIds, LocalDateTime from,
                                                  LocalDateTime to) {
        return repository.findStatementMovements(accountIds, from, to).stream().map(mapper::toDomain).toList();
    }
}
