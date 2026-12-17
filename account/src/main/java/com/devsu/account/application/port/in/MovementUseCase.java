package com.devsu.account.application.port.in;

import com.devsu.account.domain.model.Movement;
import com.devsu.account.domain.model.PageResult;

public interface MovementUseCase {
    Movement register(RegisterMovementCommand command);

    Movement getById(Long id);

    PageResult<Movement> list(String accountNumber, int page, int size);

    Movement correct(Long id, CorrectMovementCommand command);
}
