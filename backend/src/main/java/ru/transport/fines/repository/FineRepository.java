package ru.transport.fines.repository;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import ru.transport.fines.entity.Fine;
import ru.transport.fines.entity.FineStatus;

import java.math.BigDecimal;
import java.util.List;

public interface FineRepository extends JpaRepository<Fine, Long> {
   @Query("""
        select f from Fine f
        join fetch f.vehicle v
        join fetch f.owner o
        where (:ownerId is null or o.id = :ownerId)
          and (:status is null or f.status = :status)
          and (:queryPattern is null or lower(v.plate) like :queryPattern
               or lower(f.description) like :queryPattern
               or lower(f.location) like :queryPattern)
        order by f.violationDate desc, f.id desc
        """)
    List<Fine> search(Long ownerId, FineStatus status, String queryPattern);

    long countByOwnerId(Long ownerId);
    long countByStatus(FineStatus status);
    long countByOwnerIdAndStatus(Long ownerId, FineStatus status);

    @Query("select coalesce(sum(f.amount), 0) from Fine f where f.status <> :status")
    BigDecimal sumAmountByStatusNot(FineStatus status);

    @Query("select coalesce(sum(f.amount), 0) from Fine f where f.owner.id = :ownerId and f.status <> :status")
    BigDecimal sumAmountByOwnerIdAndStatusNot(Long ownerId, FineStatus status);

    @EntityGraph(attributePaths = {"vehicle", "owner"})
    List<Fine> findTop5ByOrderByIdDesc();
}
