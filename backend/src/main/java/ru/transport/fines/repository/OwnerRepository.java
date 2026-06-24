package ru.transport.fines.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.transport.fines.entity.Owner;

import java.util.Optional;

public interface OwnerRepository extends JpaRepository<Owner, Long> {
    Optional<Owner> findByEmail(String email);
    boolean existsByEmail(String email);
}
