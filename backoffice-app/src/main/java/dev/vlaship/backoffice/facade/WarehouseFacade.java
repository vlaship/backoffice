package dev.vlaship.backoffice.facade;

import io.micrometer.core.annotation.Timed;
import io.micrometer.observation.annotation.Observed;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import dev.vlaship.backoffice.dto.WarehouseResponse;
import dev.vlaship.backoffice.dto.WarehouseCreateRequest;
import dev.vlaship.backoffice.dto.WarehouseUpdateRequest;
import dev.vlaship.backoffice.mapper.WarehouseMapper;
import dev.vlaship.backoffice.metrics.BusinessMetrics;
import dev.vlaship.backoffice.service.WarehouseService;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@Transactional
@RequiredArgsConstructor
@Timed("backoffice.facade")
@Observed(name = "warehouse.facade")
public class WarehouseFacade {

    private final WarehouseService service;
    private final WarehouseMapper mapper;
    private final BusinessMetrics metrics;

    public WarehouseResponse create(WarehouseCreateRequest dto) {
        var saved = service.save(mapper.toEntity(dto));
        metrics.warehouseCreated();
        return mapper.toDto(saved);
    }

    @Cacheable("warehouses")
    public WarehouseResponse find(Long id) {
        return mapper.toDto(service.find(id));
    }

    public Page<WarehouseResponse> findAll(Pageable pageable) {
        return service.findAll(pageable).map(mapper::toDto);
    }

    public List<WarehouseResponse> findAll(String name, Sort sort) {
        return service.findAll(name, sort).stream().map(mapper::toDto).toList();
    }

    public List<WarehouseResponse> findAll(Long productId, Sort sort) {
        return service.findAll(productId, sort).stream().map(mapper::toDto).toList();
    }

    @CacheEvict(value = "warehouses", key = "#dto.id")
    public WarehouseResponse update(WarehouseUpdateRequest dto) {
        var warehouse = service.find(dto.getId());
        mapper.updateEntity(dto, warehouse);
        var result = mapper.toDto(service.save(warehouse));
        metrics.warehouseUpdated();
        return result;
    }

    @CacheEvict(value = "warehouses", key = "#id")
    public void delete(Long id) {
        service.delete(service.find(id));
        metrics.warehouseDeleted();
    }
}
