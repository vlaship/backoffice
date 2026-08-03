package dev.vlaship.backoffice.service;

import dev.vlaship.backoffice.domain.Warehouse;
import dev.vlaship.backoffice.exception.NotFoundException;
import dev.vlaship.backoffice.repository.WarehouseRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import io.micrometer.observation.annotation.Observed;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
@Observed(name = "db.warehouse")
public class WarehouseService {

    private final WarehouseRepository repository;

    public Warehouse find(Long id) {
        return repository.findById(id).orElseThrow(() -> new NotFoundException("Warehouse", id));
    }

    public Page<Warehouse> findAll(Pageable pageable) {
        return repository.findAll(pageable);
    }

    public List<Warehouse> findAll(String name, Sort sort) {
        return repository.findAllByName(name, sort);
    }

    public List<Warehouse> findAll(Long productId, Sort sort) {
        return repository.findAllByProductId(productId, sort);
    }

    @Transactional
    public Warehouse save(Warehouse warehouse) {
        return repository.save(warehouse);
    }

    @Transactional
    public void delete(Warehouse warehouse) {
        repository.delete(warehouse);
    }
}
