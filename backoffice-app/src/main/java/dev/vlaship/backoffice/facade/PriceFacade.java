package dev.vlaship.backoffice.facade;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import dev.vlaship.backoffice.dto.BetweenPrice;
import dev.vlaship.backoffice.dto.PriceDto;
import dev.vlaship.backoffice.exception.DeleteException;
import dev.vlaship.backoffice.model.Price;
import dev.vlaship.backoffice.mapper.PriceMapper;
import dev.vlaship.backoffice.service.PriceService;
import dev.vlaship.backoffice.service.ProductService;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Slf4j
@Service
@Transactional
@RequiredArgsConstructor
public class PriceFacade {

    private final PriceService service;
    private final PriceMapper mapper;
    private final ProductService productService;

    public List<PriceDto> findAll(String currency, BigDecimal from, BigDecimal to, Pageable pageable) {
        return service.findAll(currency, from, to, pageable)
                .stream()
                .map(mapper::map)
                .toList();
    }

    public List<PriceDto> findAll(BetweenPrice betweenPrice, Pageable pageable) {
        return findAll(betweenPrice.getCurrency(), betweenPrice.getFrom(), betweenPrice.getTo(), pageable);
    }

    public List<PriceDto> findAll(Long productId, Pageable pageable) {
        return service.findAll(productService.get(productId), pageable)
                .stream()
                .map(mapper::map)
                .toList();
    }

    public List<PriceDto> findAll(String currency, Pageable pageable) {
        return service.findAll(currency, pageable)
                .stream()
                .map(mapper::map)
                .toList();
    }

    protected void checkForDelete(Price price) {
        if (service.countAllByProduct(price.getProduct()) < 2) {
            throw new DeleteException("last " + price + " in " + price.getProduct());
        }
    }

    public Price get(Long id) {
        return service.find(id);
    }

    private Price get(PriceDto d) {
        return get(d.getId());
    }

    public PriceDto update(PriceDto dto) {
        Price m = mapper.merge(dto, get(dto));
        final Price saved = service.save(m);
        return mapper.map(saved);
    }

    public void delete(Long id) {
        final Price m = get(id);
        checkForDelete(m);
        service.delete(m);
    }

    public PriceDto find(Long id) {
        return mapper.map(service.find(id));
    }

    public List<PriceDto> findAll(Pageable pageable) {
        return service.findAll(pageable)
                .stream()
                .map(mapper::map)
                .toList();
    }

}
