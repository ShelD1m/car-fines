package ru.transport.fines.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import ru.transport.fines.dto.VehicleDtos;
import ru.transport.fines.entity.UserEntity;
import ru.transport.fines.service.AuthService;
import ru.transport.fines.service.VehicleService;

import java.util.List;

@RestController
@RequestMapping("/api/vehicles")
public class VehicleController {
    private final VehicleService vehicleService;
    private final AuthService authService;

    public VehicleController(VehicleService vehicleService, AuthService authService) {
        this.vehicleService = vehicleService;
        this.authService = authService;
    }

    @GetMapping
    public List<VehicleDtos.VehicleResponse> search(Authentication authentication,
                                                    @RequestParam(required = false) String query,
                                                    @RequestParam(required = false) String category) {
        UserEntity user = authService.requireUser(authentication);
        return vehicleService.search(user, query, category);
    }

    @GetMapping("/{id}")
    public VehicleDtos.VehicleResponse findById(Authentication authentication, @PathVariable Long id) {
        UserEntity user = authService.requireUser(authentication);
        return vehicleService.findById(user, id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public VehicleDtos.VehicleResponse create(@Valid @RequestBody VehicleDtos.VehicleRequest request) {
        return vehicleService.create(request);
    }

    @PutMapping("/{id}")
    public VehicleDtos.VehicleResponse update(@PathVariable Long id,
                                              @Valid @RequestBody VehicleDtos.VehicleRequest request) {
        return vehicleService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        vehicleService.delete(id);
    }
}
