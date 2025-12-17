package dev.vlaship.backoffice.controller;

import dev.vlaship.backoffice.api.CategoryApi;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import dev.vlaship.backoffice.dto.CategoryDto;
import dev.vlaship.backoffice.facade.CategoryFacade;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class CategoryController implements CategoryApi {

    private final CategoryFacade facade;

    @Override
    public CategoryDto createCategory(CategoryDto categoryDto) {
        return facade.create(categoryDto);
    }

    @Override
    public List<CategoryDto> getCategoryByName(String name, Pageable pageable) {
        return facade.findAll(name, pageable);
    }

    @Override
    public List<CategoryDto> getCategories(Pageable pageable) {
        return facade.findAll(pageable);
    }

    @Override
    public CategoryDto updateCategory(CategoryDto dto) {
        return facade.update(dto);
    }

    @Override
    public void deleteCategory(Long id) {
        facade.delete(id);
    }

    @Override
    public CategoryDto getCategoryById(Long id) {
        return facade.find(id);
    }
}
