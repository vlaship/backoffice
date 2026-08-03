package dev.vlaship.backoffice.facade;

import io.micrometer.core.annotation.Timed;
import io.micrometer.observation.annotation.Observed;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import dev.vlaship.backoffice.dto.CategoryResponse;
import dev.vlaship.backoffice.dto.CategoryCreateRequest;
import dev.vlaship.backoffice.dto.CategoryUpdateRequest;
import dev.vlaship.backoffice.exception.DeleteException;
import dev.vlaship.backoffice.domain.Category;
import dev.vlaship.backoffice.mapper.CategoryMapper;
import dev.vlaship.backoffice.metrics.BusinessMetrics;
import dev.vlaship.backoffice.service.CategoryService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@Transactional
@RequiredArgsConstructor
@Timed("backoffice.facade")
@Observed(name = "category.facade")
public class CategoryFacade {

    private final CategoryMapper converter;
    private final CategoryService service;
    private final BusinessMetrics metrics;

    public CategoryResponse create(CategoryCreateRequest request) {
        var parent = request.getParentId() != null ? service.find(request.getParentId()) : null;
        var saved = service.save(converter.toEntity(request, parent));
        metrics.categoryCreated();
        return converter.toDto(saved);
    }

    @CacheEvict(value = "categories", key = "#dto.id")
    public CategoryResponse update(CategoryUpdateRequest dto) {
        var m = service.find(dto.getId());
        var parent = dto.getParentId() != null ? service.find(dto.getParentId()) : null;
        converter.updateEntity(dto, m, parent);
        var result = converter.toDto(service.save(m));
        metrics.categoryUpdated();
        return result;
    }

    @CacheEvict(value = "categories", key = "#id")
    public void delete(Long id) {
        var m = service.find(id);
        checkForDelete(m);
        service.delete(m);
        metrics.categoryDeleted();
    }

    @Cacheable("categories")
    public CategoryResponse find(Long id) {
        return converter.toDto(service.find(id));
    }

    public Page<CategoryResponse> findAll(Pageable pageable) {
        return service.findAll(pageable).map(converter::toDto);
    }

    public List<CategoryResponse> findAll(String name, Sort sort) {
        return service.findAll(name, sort).stream().map(converter::toDto).toList();
    }

    private void checkForDelete(Category category) {
        if (!category.getSubCategories().isEmpty()) {
            throw new DeleteException("Category " + category + " cannot be deleted because it has subcategories");
        }
        if (!category.getProducts().isEmpty()) {
            throw new DeleteException("Category " + category + " cannot be deleted because it has products");
        }
    }
}
