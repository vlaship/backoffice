package dev.vlaship.backoffice.service;

import lombok.extern.slf4j.Slf4j;
import dev.vlaship.backoffice.model.Category;
import dev.vlaship.backoffice.repository.CategoryRepository;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
public class CategoryService extends AbstractService<Category> {

    private final CategoryRepository repository;

    @Transactional(readOnly = true)
    public List<Category> findAll(String name, Pageable pageable) {
        log.debug("find all categories by name: {}", name);
        return repository.findAllByName(name, pageable);
    }

    public CategoryService(final CategoryRepository repository) {
        super(repository);
        this.repository = repository;
        setTypeClass(Category.class);
    }

}
