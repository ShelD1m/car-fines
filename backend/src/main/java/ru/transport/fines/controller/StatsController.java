package ru.transport.fines.controller;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.transport.fines.dto.StatsResponse;
import ru.transport.fines.entity.UserEntity;
import ru.transport.fines.service.AuthService;
import ru.transport.fines.service.StatsService;

@RestController
@RequestMapping("/api/stats")
public class StatsController {
    private final StatsService statsService;
    private final AuthService authService;

    public StatsController(StatsService statsService, AuthService authService) {
        this.statsService = statsService;
        this.authService = authService;
    }

    @GetMapping
    public StatsResponse stats(Authentication authentication) {
        UserEntity user = authService.requireUser(authentication);
        return statsService.getStats(user);
    }
}
