package ru.transport.fines.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import ru.transport.fines.dto.OwnerDtos;
import ru.transport.fines.service.OwnerService;

import java.util.List;

@RestController
@RequestMapping("/api/owners")
public class OwnerController {
    private final OwnerService ownerService;

    public OwnerController(OwnerService ownerService) {
        this.ownerService = ownerService;
    }

    @GetMapping
    public List<OwnerDtos.OwnerResponse> findAll() {
        return ownerService.findAll();
    }

    @GetMapping("/{id}")
    public OwnerDtos.OwnerResponse findById(@PathVariable Long id) {
        return ownerService.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OwnerDtos.OwnerResponse create(@Valid @RequestBody OwnerDtos.OwnerRequest request) {
        return ownerService.create(request);
    }

    @PutMapping("/{id}")
    public OwnerDtos.OwnerResponse update(@PathVariable Long id, @Valid @RequestBody OwnerDtos.OwnerRequest request) {
        return ownerService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        ownerService.delete(id);
    }
}
