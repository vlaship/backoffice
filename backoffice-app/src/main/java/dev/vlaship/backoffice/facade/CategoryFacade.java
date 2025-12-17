package dev.vlaship.backoffice.facade;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Pageable;
import dev.vlaship.backoffice.dto.CategoryDto;
import dev.vlaship.backoffice.exception.DeleteException;
import dev.vlaship.backoffice.model.Category;
import dev.vlaship.backoffice.mapper.CategoryMapper;
import dev.vlaship.backoffice.service.CategoryService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@Transactional
@RequiredArgsConstructor
public class CategoryFacade {

    private final CategoryMapper converter;
    private final CategoryService service;

    public CategoryDto create(CategoryDto categoryDto) {
        final Category converted = converter.map(categoryDto);
        final Category saved = service.save(converted);
        return converter.map(saved);
    }

    protected void checkForDelete(Category category) {
        if (!category.getSubCategories().isEmpty()) {
            throw new DeleteException("Category " + category + " cannot be deleted because it has subcategories");
        }
        if (!category.getProducts().isEmpty()) {
            throw new DeleteException("Category " + category + " cannot be deleted because it has products");
        }
    }

    public List<CategoryDto> findAll(String name, Pageable pageable
    ) {
        return service.findAll(name, pageable)
                .stream()
                .map(converter::map)
                .toList();
    }

    public Category get(Long id) {
        return service.find(id);
    }

    private Category get(CategoryDto d) {
        return get(d.getId());
    }

    public CategoryDto update(CategoryDto dto) {
        var m = converter.merge(dto, get(dto));
        var saved = service.save(m);
        return converter.map(saved);
    }

    public void delete(Long id) {
        var m = get(id);
        checkForDelete(m);
        service.delete(m);
    }

    public CategoryDto find(Long id) {
        return converter.map(service.find(id));
    }

    public List<CategoryDto> findAll(Pageable pageable) {
        return service.findAll(pageable).stream().map(converter::map).toList();
    }

}
