package dev.vlaship.backoffice.service;

import dev.vlaship.backoffice.domain.Category;
import dev.vlaship.backoffice.exception.NotFoundException;
import dev.vlaship.backoffice.repository.CategoryRepository;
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
@Observed(name = "db.category")
public class CategoryService {

    private final CategoryRepository repository;

    public Category find(Long id) {
        return repository.findById(id).orElseThrow(() -> new NotFoundException("Category", id));
    }

    public Page<Category> findAll(Pageable pageable) {
        return repository.findAll(pageable);
    }

    public List<Category> findAll(String name, Sort sort) {
        log.debug("find all categories by name: {}", name);
        return repository.findAllByName(name, sort);
    }

    @Transactional
    public Category save(Category category) {
        return repository.save(category);
    }

    @Transactional
    public void delete(Category category) {
        repository.delete(category);
    }
}
