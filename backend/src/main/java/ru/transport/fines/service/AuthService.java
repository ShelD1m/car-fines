package ru.transport.fines.service;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.transport.fines.dto.AuthDtos;
import ru.transport.fines.entity.Owner;
import ru.transport.fines.entity.UserEntity;
import ru.transport.fines.entity.UserRole;
import ru.transport.fines.exception.ForbiddenOperationException;
import ru.transport.fines.repository.OwnerRepository;
import ru.transport.fines.repository.UserRepository;
import ru.transport.fines.security.AppUserDetails;

@Service
public class AuthService {
    private final AuthenticationManager authenticationManager;
    private final PasswordEncoder passwordEncoder;
    private final UserRepository userRepository;
    private final OwnerRepository ownerRepository;

    public AuthService(AuthenticationManager authenticationManager,
                       PasswordEncoder passwordEncoder,
                       UserRepository userRepository,
                       OwnerRepository ownerRepository) {
        this.authenticationManager = authenticationManager;
        this.passwordEncoder = passwordEncoder;
        this.userRepository = userRepository;
        this.ownerRepository = ownerRepository;
    }

    @Transactional
    public AuthDtos.UserResponse register(AuthDtos.RegisterRequest request) {
        if (userRepository.existsByUsername(request.username())) {
            throw new IllegalArgumentException("Пользователь с таким логином уже существует");
        }
        if (userRepository.existsByEmail(request.email())) {
            throw new IllegalArgumentException("Пользователь с таким email уже существует");
        }

        Owner owner = new Owner();
        owner.setLastName(request.lastName());
        owner.setFirstName(request.firstName());
        owner.setMiddleName(request.middleName());
        owner.setPhone(request.phone());
        owner.setEmail(request.email());
        owner = ownerRepository.save(owner);

        UserEntity user = new UserEntity();
        user.setUsername(request.username());
        user.setEmail(request.email());
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setRole(UserRole.USER);
        user.setOwner(owner);
        user = userRepository.save(user);
        return toUserResponse(user);
    }

    public AuthDtos.UserResponse login(AuthDtos.LoginRequest request, HttpServletRequest servletRequest) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.username(), request.password())
        );
        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(authentication);
        SecurityContextHolder.setContext(context);
        servletRequest.getSession(true).setAttribute(
                HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY,
                context
        );
        AppUserDetails details = (AppUserDetails) authentication.getPrincipal();
        return toUserResponse(details.getUser());
    }

    public AuthDtos.UserResponse currentUser(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()
                || !(authentication.getPrincipal() instanceof AppUserDetails details)) {
            return AuthDtos.UserResponse.anonymous();
        }
        return toUserResponse(details.getUser());
    }

    public void logout(HttpServletRequest servletRequest) {
        SecurityContextHolder.clearContext();
        if (servletRequest.getSession(false) != null) {
            servletRequest.getSession(false).invalidate();
        }
    }

    public UserEntity requireUser(Authentication authentication) {
        if (authentication == null || !(authentication.getPrincipal() instanceof AppUserDetails details)) {
            throw new ForbiddenOperationException("Необходимо выполнить вход");
        }
        return details.getUser();
    }

    public AuthDtos.UserResponse toUserResponse(UserEntity user) {
        Long ownerId = user.getOwner() != null ? user.getOwner().getId() : null;
        String ownerName = user.getOwner() != null ? user.getOwner().getFullName() : null;
        return new AuthDtos.UserResponse(
                true,
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getRole(),
                ownerId,
                ownerName
        );
    }
}
