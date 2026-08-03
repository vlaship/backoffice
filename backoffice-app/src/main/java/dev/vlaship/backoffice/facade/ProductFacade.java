package dev.vlaship.backoffice.facade;

import io.micrometer.core.annotation.Timed;
import io.micrometer.observation.annotation.Observed;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import dev.vlaship.backoffice.dto.ProductResponse;
import dev.vlaship.backoffice.dto.ProductCreateRequest;
import dev.vlaship.backoffice.dto.ProductUpdateRequest;
import dev.vlaship.backoffice.exception.DeleteException;
import dev.vlaship.backoffice.mapper.ProductMapper;
import dev.vlaship.backoffice.metrics.BusinessMetrics;
import dev.vlaship.backoffice.service.CategoryService;
import dev.vlaship.backoffice.service.ProductService;
import dev.vlaship.backoffice.service.WarehouseService;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Slf4j
@Service
@Transactional
@RequiredArgsConstructor
@Timed("backoffice.facade")
@Observed(name = "product.facade")
public class ProductFacade {

    private final CategoryService categoryService;
    private final WarehouseService warehouseService;
    private final ProductMapper mapper;
    private final ProductService service;
    private final BusinessMetrics metrics;

    public Page<ProductResponse> findAll(Pageable pageable) {
        return service.findAll(pageable).map(mapper::toDto);
    }

    public List<ProductResponse> findAll(Long categoryId, Sort sort) {
        return service.findAll(categoryId, sort).stream().map(mapper::toDto).toList();
    }

    public List<ProductResponse> findAll(String name, Sort sort) {
        return service.findAll(name, sort).stream().map(mapper::toDto).toList();
    }

    public List<ProductResponse> findAllByPriceRange(BigDecimal from, BigDecimal to, Sort sort) {
        return service.findAllByPriceRange(from, to, sort).stream().map(mapper::toDto).toList();
    }

    public List<ProductResponse> findAllByWarehouse(Long warehouseId, Sort sort) {
        return service.findAllByWarehouse(warehouseId, sort).stream().map(mapper::toDto).toList();
    }

    public ProductResponse create(ProductCreateRequest productCreateRequest) {
        var category = categoryService.find(productCreateRequest.getCategoryId());
        var converted = mapper.toEntity(productCreateRequest, category);
        var saved = service.save(converted);
        metrics.productCreated();
        return mapper.toDto(saved);
    }

    public ProductResponse addWarehouse(Long warehouseId, Long productId) {
        var warehouse = warehouseService.find(warehouseId);
        var found = service.find(productId);
        found.getWarehouses().add(warehouse);
        return mapper.toDto(service.save(found));
    }

    public ProductResponse addCategory(Long categoryId, Long productId) {
        var category = categoryService.find(categoryId);
        var found = service.find(productId);
        found.getCategories().add(category);
        return mapper.toDto(service.save(found));
    }

    public ProductResponse removeCategory(Long categoryId, Long productId) {
        var found = service.find(productId);
        if (found.getCategories().size() < 2) {
            throw new DeleteException("last Category in Product");
        }
        var category = categoryService.find(categoryId);
        found.getCategories().remove(category);
        return mapper.toDto(service.save(found));
    }

    public ProductResponse removeWarehouse(Long warehouseId, Long productId) {
        var found = service.find(productId);
        var warehouse = warehouseService.find(warehouseId);
        found.getWarehouses().remove(warehouse);
        return mapper.toDto(service.save(found));
    }

    @CacheEvict(value = "products", key = "#dto.id")
    public ProductResponse update(ProductUpdateRequest dto) {
        var product = service.find(dto.getId());
        mapper.updateEntity(dto, product);
        var result = mapper.toDto(service.save(product));
        metrics.productUpdated();
        return result;
    }

    @CacheEvict(value = "products", key = "#id")
    public void delete(Long id) {
        service.delete(service.find(id));
        metrics.productDeleted();
    }

    @Cacheable("products")
    public ProductResponse find(Long id) {
        return mapper.toDto(service.find(id));
    }
}
