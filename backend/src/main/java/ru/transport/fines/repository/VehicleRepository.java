package ru.transport.fines.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import ru.transport.fines.entity.Vehicle;

import java.util.List;
import java.util.Optional;

public interface VehicleRepository extends JpaRepository<Vehicle, Long> {
    Optional<Vehicle> findByPlateIgnoreCase(String plate);
    Optional<Vehicle> findByVinIgnoreCase(String vin);

    @Query("""
        select v from Vehicle v
        join fetch v.owner o
        where (:ownerId is null or o.id = :ownerId)
          and (:queryPattern is null or lower(v.plate) like :queryPattern
               or lower(v.brand) like :queryPattern
               or lower(v.model) like :queryPattern)
          and (:category is null or lower(v.category) = :category)
        order by v.id desc
        """)
    List<Vehicle> search(Long ownerId, String queryPattern, String category);
}
