package dev.vlaship.backoffice.service;

import lombok.extern.slf4j.Slf4j;
import dev.vlaship.backoffice.model.Price;
import dev.vlaship.backoffice.model.Product;
import dev.vlaship.backoffice.repository.PriceRepository;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Currency;
import java.util.List;

@Slf4j
@Service
@Transactional
public class PriceService extends AbstractService<Price> {

    private final PriceRepository repository;

    public List<Price> findAll(String currency, Pageable pageable) {
        return repository.findAllByCurrency(Currency.getInstance(currency.toUpperCase()), pageable);
    }

    public List<Price> findAll(Product product, Pageable pageable) {
        return repository.findAllByProduct(product, pageable);
    }

    public List<Price> findAll(String currency, BigDecimal from, BigDecimal to, Pageable pageable) {
        return repository.findAllByAmountBetweenAndCurrency(
                from,
                to,
                Currency.getInstance(currency.toUpperCase()),
                pageable
        );
    }

    public int countAllByProduct(Product product) {
        return repository.countAllByProduct(product);
    }

    public PriceService(final PriceRepository repository) {
        super(repository);
        this.repository = repository;
        setTypeClass(Price.class);
    }

}
