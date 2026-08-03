package dev.vlaship.backoffice.repository;

import dev.vlaship.backoffice.domain.Warehouse;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface WarehouseRepository extends JpaRepository<Warehouse, Long> {

    @Query("SELECT w FROM Warehouse w WHERE LOWER(w.name) LIKE LOWER(CONCAT('%', :name, '%'))")
    List<Warehouse> findAllByName(@Param("name") String name, Sort sort);

    @Query("SELECT w FROM Warehouse w INNER JOIN w.products p WHERE p.id = :productId")
    List<Warehouse> findAllByProductId(@Param("productId") Long productId, Sort sort);
}
