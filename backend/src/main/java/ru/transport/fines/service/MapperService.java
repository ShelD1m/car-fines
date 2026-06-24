package ru.transport.fines.service;

import org.springframework.stereotype.Service;
import ru.transport.fines.dto.FineDtos;
import ru.transport.fines.dto.OwnerDtos;
import ru.transport.fines.dto.VehicleDtos;
import ru.transport.fines.entity.Fine;
import ru.transport.fines.entity.Owner;
import ru.transport.fines.entity.Vehicle;

@Service
public class MapperService {
    public OwnerDtos.OwnerResponse toOwnerResponse(Owner owner) {
        return new OwnerDtos.OwnerResponse(
                owner.getId(),
                owner.getLastName(),
                owner.getFirstName(),
                owner.getMiddleName(),
                owner.getFullName(),
                owner.getPhone(),
                owner.getEmail(),
                owner.getBirthDate()
        );
    }

    public VehicleDtos.VehicleResponse toVehicleResponse(Vehicle vehicle) {
        return new VehicleDtos.VehicleResponse(
                vehicle.getId(),
                vehicle.getPlate(),
                vehicle.getVin(),
                vehicle.getBrand(),
                vehicle.getModel(),
                vehicle.getCategory(),
                vehicle.getColor(),
                vehicle.getProductionYear(),
                vehicle.getRegisteredAt(),
                vehicle.getOwner().getId(),
                vehicle.getOwner().getFullName()
        );
    }

    public FineDtos.FineResponse toFineResponse(Fine fine) {
        Vehicle vehicle = fine.getVehicle();
        return new FineDtos.FineResponse(
                fine.getId(),
                vehicle.getId(),
                vehicle.getPlate(),
                vehicle.getBrand() + " " + vehicle.getModel(),
                fine.getOwner().getId(),
                fine.getOwner().getFullName(),
                fine.getViolationDate(),
                fine.getLocation(),
                fine.getDescription(),
                fine.getAmount(),
                fine.getStatus(),
                fine.getDueDate(),
                fine.getPaidAt()
        );
    }
}
