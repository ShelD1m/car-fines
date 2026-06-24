package ru.transport.fines.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.transport.fines.dto.StatsResponse;
import ru.transport.fines.entity.FineStatus;
import ru.transport.fines.entity.UserEntity;
import ru.transport.fines.entity.UserRole;
import ru.transport.fines.exception.ForbiddenOperationException;
import ru.transport.fines.repository.FineRepository;
import ru.transport.fines.repository.OwnerRepository;
import ru.transport.fines.repository.VehicleRepository;

@Service
public class StatsService {
    private final VehicleRepository vehicleRepository;
    private final OwnerRepository ownerRepository;
    private final FineRepository fineRepository;
    private final FineService fineService;
    private final MapperService mapperService;

    public StatsService(VehicleRepository vehicleRepository,
                        OwnerRepository ownerRepository,
                        FineRepository fineRepository,
                        FineService fineService,
                        MapperService mapperService) {
        this.vehicleRepository = vehicleRepository;
        this.ownerRepository = ownerRepository;
        this.fineRepository = fineRepository;
        this.fineService = fineService;
        this.mapperService = mapperService;
    }

    @Transactional(readOnly = true)
    public StatsResponse getStats(UserEntity user) {
        if (user.getRole() == UserRole.ADMIN) {
            return new StatsResponse(
                    vehicleRepository.count(),
                    ownerRepository.count(),
                    fineRepository.count(),
                    fineRepository.countByStatus(FineStatus.UNPAID) + fineRepository.countByStatus(FineStatus.OVERDUE),
                    fineRepository.countByStatus(FineStatus.PAID),
                    fineRepository.sumAmountByStatusNot(FineStatus.PAID),
                    fineService.lastFines()
            );
        }
        if (user.getOwner() == null) {
            throw new ForbiddenOperationException("К пользователю не привязан владелец");
        }
        Long ownerId = user.getOwner().getId();
        return new StatsResponse(
                vehicleRepository.search(ownerId, null, null).size(),
                1,
                fineRepository.countByOwnerId(ownerId),
                fineRepository.countByOwnerIdAndStatus(ownerId, FineStatus.UNPAID)
                        + fineRepository.countByOwnerIdAndStatus(ownerId, FineStatus.OVERDUE),
                fineRepository.countByOwnerIdAndStatus(ownerId, FineStatus.PAID),
                fineRepository.sumAmountByOwnerIdAndStatusNot(ownerId, FineStatus.PAID),
                fineRepository.search(ownerId, null, null).stream()
                        .limit(5)
                        .map(mapperService::toFineResponse)
                        .toList()
        );
    }
}
