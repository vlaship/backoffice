package dev.vlaship.backoffice.service;

import dev.vlaship.backoffice.domain.Product;
import dev.vlaship.backoffice.exception.NotFoundException;
import dev.vlaship.backoffice.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import io.micrometer.observation.annotation.Observed;

import java.math.BigDecimal;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
@Observed(name = "db.product")
@Transactional(readOnly = true)
public class ProductService {

    private final ProductRepository repository;

    public Product find(Long id) {
        return repository.findById(id).orElseThrow(() -> new NotFoundException("Product", id));
    }

    public Page<Product> findAll(Pageable pageable) {
        var idPage = repository.findPageIds(pageable);
        if (idPage.isEmpty()) {
            return idPage.map(id -> null);
        }
        var products = repository.findAllByIdIn(idPage.getContent(), pageable.getSort());
        return new PageImpl<>(products, pageable, idPage.getTotalElements());
    }

    public List<Product> findAll(String name, Sort sort) {
        return repository.findAllByName(name, sort);
    }

    public List<Product> findAll(Long categoryId, Sort sort) {
        return repository.findAllByCategories(List.of(categoryId), sort);
    }

    public List<Product> findAllByPriceRange(BigDecimal from, BigDecimal to, Sort sort) {
        return repository.findAllByPriceBetween(from, to, sort);
    }

    public List<Product> findAllByWarehouse(Long warehouseId, Sort sort) {
        return repository.findAllByWarehouseId(warehouseId, sort);
    }

    @Transactional
    public Product save(Product product) {
        return repository.save(product);
    }

    @Transactional
    public void delete(Product product) {
        repository.delete(product);
    }
}
