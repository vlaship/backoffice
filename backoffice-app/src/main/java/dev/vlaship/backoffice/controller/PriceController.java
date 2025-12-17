package dev.vlaship.backoffice.controller;

import dev.vlaship.backoffice.api.PriceApi;
import lombok.RequiredArgsConstructor;
import dev.vlaship.backoffice.dto.BetweenPrice;
import dev.vlaship.backoffice.dto.PriceDto;
import dev.vlaship.backoffice.dto.ProductDto;
import dev.vlaship.backoffice.facade.PriceFacade;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequiredArgsConstructor
public class PriceController implements PriceApi {

    private final PriceFacade facade;

    @Override
    public void deletePrice(Long id) {
        facade.delete(id);
    }

    @Override
    public PriceDto getPriceById(Long id) {
        return facade.find(id);
    }

    @Override
    public List<PriceDto> getPrices(Pageable pageable) {
        return facade.findAll(pageable);
    }

    @Override
    public List<PriceDto> getPricesBetween(Pageable pageable, BetweenPrice betweenPrice) {
        return facade.findAll(betweenPrice, pageable);
    }

    @Override
    public List<PriceDto> getPricesBetweenAndCurrency(String currency, BigDecimal from, BigDecimal to, Pageable pageable) {
        return facade.findAll(currency, from, to, pageable);
    }

    @Override
    public List<PriceDto> getPricesByCurrency(String currency, Pageable pageable) {
        return facade.findAll(currency, pageable);
    }

    @Override
    public List<PriceDto> getPricesByProduct(Pageable pageable, ProductDto productDto) {
        return facade.findAll(productDto.getId(), pageable);
    }

    @Override
    public List<PriceDto> getPricesByProductId(Long productId, Pageable pageable) {
        return facade.findAll(productId, pageable);
    }

    @Override
    public PriceDto updatePrice(PriceDto priceDto) {
        return facade.update(priceDto);
    }
}
