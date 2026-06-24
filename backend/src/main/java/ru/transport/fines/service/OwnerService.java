package ru.transport.fines.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.transport.fines.dto.OwnerDtos;
import ru.transport.fines.entity.Owner;
import ru.transport.fines.exception.NotFoundException;
import ru.transport.fines.repository.OwnerRepository;

import java.util.List;

@Service
public class OwnerService {
    private final OwnerRepository ownerRepository;
    private final MapperService mapperService;

    public OwnerService(OwnerRepository ownerRepository, MapperService mapperService) {
        this.ownerRepository = ownerRepository;
        this.mapperService = mapperService;
    }

    @Transactional(readOnly = true)
    public List<OwnerDtos.OwnerResponse> findAll() {
        return ownerRepository.findAll().stream()
                .map(mapperService::toOwnerResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public Owner findEntity(Long id) {
        return ownerRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Владелец не найден"));
    }

    @Transactional(readOnly = true)
    public OwnerDtos.OwnerResponse findById(Long id) {
        return mapperService.toOwnerResponse(findEntity(id));
    }

    @Transactional
    public OwnerDtos.OwnerResponse create(OwnerDtos.OwnerRequest request) {
        checkEmailUnique(null, request.email());
        Owner owner = new Owner();
        apply(owner, request);
        return mapperService.toOwnerResponse(ownerRepository.save(owner));
    }

    @Transactional
    public OwnerDtos.OwnerResponse update(Long id, OwnerDtos.OwnerRequest request) {
        Owner owner = findEntity(id);
        checkEmailUnique(id, request.email());
        apply(owner, request);
        return mapperService.toOwnerResponse(ownerRepository.save(owner));
    }

    @Transactional
    public void delete(Long id) {
        if (!ownerRepository.existsById(id)) {
            throw new NotFoundException("Владелец не найден");
        }
        ownerRepository.deleteById(id);
    }

    private void apply(Owner owner, OwnerDtos.OwnerRequest request) {
        owner.setLastName(request.lastName());
        owner.setFirstName(request.firstName());
        owner.setMiddleName(request.middleName());
        owner.setPhone(request.phone());
        owner.setEmail(request.email());
        owner.setBirthDate(request.birthDate());
    }

    private void checkEmailUnique(Long currentId, String email) {
        ownerRepository.findByEmail(email).ifPresent(owner -> {
            if (currentId == null || !owner.getId().equals(currentId)) {
                throw new IllegalArgumentException("Владелец с таким email уже существует");
            }
        });
    }
}
