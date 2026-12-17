package com.devsu.account.infrastructure.adapter.in.web;

import com.devsu.account.application.port.in.MovementUseCase;
import com.devsu.account.domain.model.Movement;
import com.devsu.account.infrastructure.adapter.in.web.dto.CorrectMovementRequest;
import com.devsu.account.infrastructure.adapter.in.web.dto.MovementResponse;
import com.devsu.account.infrastructure.adapter.in.web.dto.PageResponse;
import com.devsu.account.infrastructure.adapter.in.web.dto.RegisterMovementRequest;
import com.devsu.account.infrastructure.adapter.in.web.mapper.AccountWebMapper;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@Validated
@RestController
@RequestMapping("/api/movimientos")
@RequiredArgsConstructor
public class MovementController {
    private final MovementUseCase movementUseCase;
    private final AccountWebMapper mapper;

    @GetMapping
    public PageResponse<MovementResponse> list(
            @RequestParam(required = false) String accountNumber,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size) {
        return PageResponse.from(movementUseCase.list(accountNumber, page, size).map(mapper::toResponse));
    }

    @GetMapping("/{id}")
    public MovementResponse get(@PathVariable Long id) {
        return mapper.toResponse(movementUseCase.getById(id));
    }

    @PostMapping
    public ResponseEntity<MovementResponse> register(@Valid @RequestBody RegisterMovementRequest request) {
        Movement created = movementUseCase.register(mapper.toCommand(request));
        var location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(created.getId()).toUri();
        return ResponseEntity.created(location).body(mapper.toResponse(created));
    }

    @PutMapping("/{id}")
    public MovementResponse correct(@PathVariable Long id, @Valid @RequestBody CorrectMovementRequest request) {
        return mapper.toResponse(movementUseCase.correct(id, mapper.toCommand(request)));
    }
}
