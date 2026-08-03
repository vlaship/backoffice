package dev.vlaship.backoffice.repository;

import org.springframework.data.jpa.repository.EntityGraph;
import dev.vlaship.backoffice.domain.Product;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product, Long> {

    @EntityGraph(value = "Product.warehouses_categories", type = EntityGraph.EntityGraphType.LOAD)
    Optional<Product> findById(@Param("id") Long id);

    @EntityGraph(value = "Product.warehouses_categories", type = EntityGraph.EntityGraphType.LOAD)
    List<Product> findAll();

    @EntityGraph(value = "Product.warehouses_categories", type = EntityGraph.EntityGraphType.LOAD)
    @Query("SELECT p FROM Product p WHERE LOWER(p.name) LIKE LOWER(CONCAT('%', :name, '%'))")
    List<Product> findAllByName(@Param("name") String name, Sort sort);

    @EntityGraph(value = "Product.warehouses_categories", type = EntityGraph.EntityGraphType.LOAD)
    List<Product> findAllByPriceBetween(BigDecimal from, BigDecimal to, Sort sort);

    @EntityGraph(value = "Product.warehouses_categories", type = EntityGraph.EntityGraphType.LOAD)
    @Query("""
            SELECT prod FROM Product prod
            INNER JOIN prod.categories cat ON cat.id IN :categoryIds
            """)
    List<Product> findAllByCategories(List<Long> categoryIds, Sort sort);

    @EntityGraph(value = "Product.warehouses_categories", type = EntityGraph.EntityGraphType.LOAD)
    @Query("""
            SELECT prod FROM Product prod
            INNER JOIN prod.warehouses w ON w.id = :warehouseId
            """)
    List<Product> findAllByWarehouseId(@Param("warehouseId") Long warehouseId, Sort sort);

    @Query("SELECT p.id FROM Product p")
    org.springframework.data.domain.Page<Long> findPageIds(Pageable pageable);

    @EntityGraph(value = "Product.warehouses_categories", type = EntityGraph.EntityGraphType.LOAD)
    @Query("SELECT p FROM Product p WHERE p.id IN :ids")
    List<Product> findAllByIdIn(@Param("ids") List<Long> ids, Sort sort);
}
