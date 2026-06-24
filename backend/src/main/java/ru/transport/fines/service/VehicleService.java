package ru.transport.fines.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.transport.fines.dto.VehicleDtos;
import ru.transport.fines.entity.Owner;
import ru.transport.fines.entity.UserEntity;
import ru.transport.fines.entity.UserRole;
import ru.transport.fines.entity.Vehicle;
import ru.transport.fines.exception.ForbiddenOperationException;
import ru.transport.fines.exception.NotFoundException;
import ru.transport.fines.repository.VehicleRepository;

import java.util.List;

@Service
public class VehicleService {
    private final VehicleRepository vehicleRepository;
    private final OwnerService ownerService;
    private final MapperService mapperService;

    public VehicleService(VehicleRepository vehicleRepository, OwnerService ownerService, MapperService mapperService) {
        this.vehicleRepository = vehicleRepository;
        this.ownerService = ownerService;
        this.mapperService = mapperService;
    }

    @Transactional(readOnly = true)
    public List<VehicleDtos.VehicleResponse> search(UserEntity user, String query, String category) {
        Long ownerId = user.getRole() == UserRole.ADMIN ? null : requireOwnerId(user);
        return vehicleRepository.search(ownerId, toLikePattern(query), toLowerValue(category)).stream()
                .map(mapperService::toVehicleResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public Vehicle findEntity(Long id) {
        return vehicleRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Автомобиль не найден"));
    }

    @Transactional(readOnly = true)
    public VehicleDtos.VehicleResponse findById(UserEntity user, Long id) {
        Vehicle vehicle = findEntity(id);
        checkReadAccess(user, vehicle);
        return mapperService.toVehicleResponse(vehicle);
    }

    @Transactional
    public VehicleDtos.VehicleResponse create(VehicleDtos.VehicleRequest request) {
        checkPlateUnique(null, request.plate());
        checkVinUnique(null, request.vin());
        Vehicle vehicle = new Vehicle();
        apply(vehicle, request);
        return mapperService.toVehicleResponse(vehicleRepository.save(vehicle));
    }

    @Transactional
    public VehicleDtos.VehicleResponse update(Long id, VehicleDtos.VehicleRequest request) {
        Vehicle vehicle = findEntity(id);
        checkPlateUnique(id, request.plate());
        checkVinUnique(id, request.vin());
        apply(vehicle, request);
        return mapperService.toVehicleResponse(vehicleRepository.save(vehicle));
    }

    @Transactional
    public void delete(Long id) {
        if (!vehicleRepository.existsById(id)) {
            throw new NotFoundException("Автомобиль не найден");
        }
        vehicleRepository.deleteById(id);
    }

    private void apply(Vehicle vehicle, VehicleDtos.VehicleRequest request) {
        Owner owner = ownerService.findEntity(request.ownerId());
        vehicle.setPlate(request.plate().trim().toUpperCase());
        vehicle.setVin(request.vin().trim().toUpperCase());
        vehicle.setBrand(request.brand().trim());
        vehicle.setModel(request.model().trim());
        vehicle.setCategory(request.category().trim());
        vehicle.setColor(request.color());
        vehicle.setProductionYear(request.productionYear());
        vehicle.setRegisteredAt(request.registeredAt());
        vehicle.setOwner(owner);
    }

    private void checkPlateUnique(Long currentId, String plate) {
        vehicleRepository.findByPlateIgnoreCase(plate.trim()).ifPresent(vehicle -> {
            if (currentId == null || !vehicle.getId().equals(currentId)) {
                throw new IllegalArgumentException("Автомобиль с таким госномером уже существует");
            }
        });
    }

    private void checkVinUnique(Long currentId, String vin) {
        vehicleRepository.findByVinIgnoreCase(vin.trim()).ifPresent(vehicle -> {
            if (currentId == null || !vehicle.getId().equals(currentId)) {
                throw new IllegalArgumentException("Автомобиль с таким VIN уже существует");
            }
        });
    }

    private void checkReadAccess(UserEntity user, Vehicle vehicle) {
        if (user.getRole() == UserRole.ADMIN) {
            return;
        }
        Long ownerId = requireOwnerId(user);
        if (!vehicle.getOwner().getId().equals(ownerId)) {
            throw new ForbiddenOperationException("Нет доступа к этому автомобилю");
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

    private String toLowerValue(String value) {
        return value == null || value.isBlank() ? null : value.trim().toLowerCase();
    }
}
