package ru.transport.fines.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import ru.transport.fines.dto.FineDtos;
import ru.transport.fines.entity.FineStatus;
import ru.transport.fines.entity.UserEntity;
import ru.transport.fines.service.AuthService;
import ru.transport.fines.service.FineService;

import java.util.List;

@RestController
@RequestMapping("/api/fines")
public class FineController {
    private final FineService fineService;
    private final AuthService authService;

    public FineController(FineService fineService, AuthService authService) {
        this.fineService = fineService;
        this.authService = authService;
    }

    @GetMapping
    public List<FineDtos.FineResponse> search(Authentication authentication,
                                              @RequestParam(required = false) FineStatus status,
                                              @RequestParam(required = false) String query) {
        UserEntity user = authService.requireUser(authentication);
        return fineService.search(user, status, query);
    }

    @GetMapping("/{id}")
    public FineDtos.FineResponse findById(Authentication authentication, @PathVariable Long id) {
        UserEntity user = authService.requireUser(authentication);
        return fineService.findById(user, id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public FineDtos.FineResponse create(@Valid @RequestBody FineDtos.FineRequest request) {
        return fineService.create(request);
    }

    @PutMapping("/{id}")
    public FineDtos.FineResponse update(@PathVariable Long id,
                                        @Valid @RequestBody FineDtos.FineRequest request) {
        return fineService.update(id, request);
    }

    @PatchMapping("/{id}/pay")
    public FineDtos.PaymentResponse pay(Authentication authentication, @PathVariable Long id) {
        UserEntity user = authService.requireUser(authentication);
        return fineService.pay(user, id);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        fineService.delete(id);
    }
}
