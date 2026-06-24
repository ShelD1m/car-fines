package ru.transport.fines.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.transport.fines.dto.FineDtos;
import ru.transport.fines.entity.*;
import ru.transport.fines.exception.ForbiddenOperationException;
import ru.transport.fines.exception.NotFoundException;
import ru.transport.fines.repository.FinePaymentRepository;
import ru.transport.fines.repository.FineRepository;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class FineService {
    private final FineRepository fineRepository;
    private final FinePaymentRepository finePaymentRepository;
    private final VehicleService vehicleService;
    private final OwnerService ownerService;
    private final MapperService mapperService;

    public FineService(FineRepository fineRepository,
                       FinePaymentRepository finePaymentRepository,
                       VehicleService vehicleService,
                       OwnerService ownerService,
                       MapperService mapperService) {
        this.fineRepository = fineRepository;
        this.finePaymentRepository = finePaymentRepository;
        this.vehicleService = vehicleService;
        this.ownerService = ownerService;
        this.mapperService = mapperService;
    }

    @Transactional(readOnly = true)
    public List<FineDtos.FineResponse> search(UserEntity user, FineStatus status, String query) {
        Long ownerId = user.getRole() == UserRole.ADMIN ? null : requireOwnerId(user);
        return fineRepository.search(ownerId, status, toLikePattern(query)).stream()
                .map(mapperService::toFineResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public Fine findEntity(Long id) {
        return fineRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Штраф не найден"));
    }

    @Transactional(readOnly = true)
    public FineDtos.FineResponse findById(UserEntity user, Long id) {
        Fine fine = findEntity(id);
        checkReadAccess(user, fine);
        return mapperService.toFineResponse(fine);
    }

    @Transactional
    public FineDtos.FineResponse create(FineDtos.FineRequest request) {
        Fine fine = new Fine();
        apply(fine, request);
        return mapperService.toFineResponse(fineRepository.save(fine));
    }

    @Transactional
    public FineDtos.FineResponse update(Long id, FineDtos.FineRequest request) {
        Fine fine = findEntity(id);
        apply(fine, request);
        if (request.status() != FineStatus.PAID) {
            fine.setPaidAt(null);
        }
        return mapperService.toFineResponse(fineRepository.save(fine));
    }

    @Transactional
    public void delete(Long id) {
        if (!fineRepository.existsById(id)) {
            throw new NotFoundException("Штраф не найден");
        }
        fineRepository.deleteById(id);
    }

    @Transactional
    public FineDtos.PaymentResponse pay(UserEntity user, Long id) {
        Fine fine = findEntity(id);
        checkReadAccess(user, fine);
        if (fine.getStatus() == FineStatus.PAID) {
            throw new IllegalArgumentException("Штраф уже оплачен");
        }
        if (fine.getStatus() == FineStatus.CANCELLED) {
            throw new IllegalArgumentException("Отмененный штраф нельзя оплатить");
        }
        fine.setStatus(FineStatus.PAID);
        fine.setPaidAt(LocalDateTime.now());
        fineRepository.save(fine);

        if (!finePaymentRepository.existsByFineId(fine.getId())) {
            FinePayment payment = new FinePayment();
            payment.setFine(fine);
            payment.setAmount(fine.getAmount());
            payment.setPaidAt(fine.getPaidAt());
            payment.setPaymentMethod("Учебная оплата");
            finePaymentRepository.save(payment);
        }

        return new FineDtos.PaymentResponse(
                fine.getId(),
                fine.getStatus(),
                fine.getPaidAt(),
                fine.getAmount(),
                "Штраф успешно оплачен"
        );
    }

    @Transactional(readOnly = true)
    public List<FineDtos.FineResponse> lastFines() {
        return fineRepository.findTop5ByOrderByIdDesc().stream()
                .map(mapperService::toFineResponse)
                .toList();
    }

    private void apply(Fine fine, FineDtos.FineRequest request) {
        Vehicle vehicle = vehicleService.findEntity(request.vehicleId());
        Owner owner = request.ownerId() != null ? ownerService.findEntity(request.ownerId()) : vehicle.getOwner();
        fine.setVehicle(vehicle);
        fine.setOwner(owner);
        fine.setViolationDate(request.violationDate());
        fine.setLocation(request.location().trim());
        fine.setDescription(request.description().trim());
        fine.setAmount(request.amount());
        fine.setStatus(request.status());
        fine.setDueDate(request.dueDate());
        if (request.status() == FineStatus.PAID && fine.getPaidAt() == null) {
            fine.setPaidAt(LocalDateTime.now());
        }
    }

    private void checkReadAccess(UserEntity user, Fine fine) {
        if (user.getRole() == UserRole.ADMIN) {
            return;
        }
        Long ownerId = requireOwnerId(user);
        if (!fine.getOwner().getId().equals(ownerId)) {
            throw new ForbiddenOperationException("Нет доступа к этому штрафу");
        }
    }

    private Long requireOwnerId(UserEntity user) {
        if (user.getOwner() == null) {
            throw new ForbiddenOperationException("К пользователю не привязан владелец");
        }
        return user.getOwner().getId();
    }

    private String toLikePattern(String value) {
        return value == null || value.isBlank() ? null : "%" + value.trim().toLowerCase() + "%";
    }
}
