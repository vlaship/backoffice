package dev.vlaship.backoffice.service;

import lombok.extern.slf4j.Slf4j;
import dev.vlaship.backoffice.model.Category;
import dev.vlaship.backoffice.model.Product;
import dev.vlaship.backoffice.repository.ProductRepository;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Currency;
import java.util.List;

@Slf4j
@Service
@Transactional
public class ProductService extends AbstractService<Product> {

    private final ProductRepository repository;

    public List<Product> findAll(String name, Pageable pageable) {
        return repository.findAllByName(name, pageable);
    }

    public List<Product> findAll(List<Category> categories, Pageable pageable) {
        var ids = categories.stream()
                .map(Category::getId)
                .toList();
        return repository.findAllByCategories(ids, pageable);
    }

    public List<Product> findAll(BigDecimal amount, String currency, Pageable pageable) {
        return repository.findAllByPrice(amount, Currency.getInstance(currency.toUpperCase()), pageable);
    }

    public ProductService(final ProductRepository repository) {
        super(repository);
        this.repository = repository;
        setTypeClass(Product.class);
    }

}
