package ru.transport.fines.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.transport.fines.entity.FinePayment;

public interface FinePaymentRepository extends JpaRepository<FinePayment, Long> {
    boolean existsByFineId(Long fineId);
}
