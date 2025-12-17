package dev.vlaship.backoffice.facade;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import dev.vlaship.backoffice.dto.PriceDto;
import dev.vlaship.backoffice.dto.ProductDto;
import dev.vlaship.backoffice.dto.ProductCreationDto;
import dev.vlaship.backoffice.exception.DeleteException;
import dev.vlaship.backoffice.model.Category;
import dev.vlaship.backoffice.model.Price;
import dev.vlaship.backoffice.model.Product;
import dev.vlaship.backoffice.mapper.PriceMapper;
import dev.vlaship.backoffice.mapper.ProductMapper;
import dev.vlaship.backoffice.service.PriceService;
import dev.vlaship.backoffice.service.ProductService;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@Transactional
@RequiredArgsConstructor
public class ProductFacade {

    private final CategoryFacade categoryFacade;
    private final ProductMapper mapper;
    private final ProductService service;
    private final PriceMapper priceMapper;
    private final PriceService priceService;

    public List<ProductDto> findAll(Long categoryId, Pageable pageable
    ) {
        return service.findAll(List.of(categoryFacade.get(categoryId)), pageable).stream()
                .map(mapper::map)
                .toList();
    }

    public List<ProductDto> findAll(String name, Pageable pageable
    ) {
        return service.findAll(name, pageable).stream()
                .map(mapper::map)
                .toList();
    }

    public List<ProductDto> findAll(PriceDto priceDto, Pageable pageable
    ) {
        return service.findAll(priceDto.getAmount(), priceDto.getCurrency(), pageable).stream()
                .map(mapper::map)
                .toList();
    }

    public ProductDto create(ProductCreationDto productCreationDto) {
        final Category category = categoryFacade.get(productCreationDto.getCategoryId());
        final Product converted = mapper.map(productCreationDto, category);

        final Product saved = service.save(converted);
        return mapper.map(saved);
    }

    public ProductDto add(PriceDto priceDto, Long productId
    ) {
        final Product found = get(productId);
        final Price price = priceMapper.map(priceDto);

        found.getPrices().add(price);
        price.setProduct(found);
        final Product saved = service.save(found);
        return mapper.map(saved);
    }

    public ProductDto add(Long categoryId, Long productId
    ) {
        final Category category = categoryFacade.get(categoryId);
        final Product found = get(productId);

        found.getCategories().add(category);

        final Product saved = service.save(found);
        return mapper.map(saved);
    }

    public ProductDto removeCategory(Long categoryId, Long productId
    ) {
        final Product found = get(productId);

        if (found.getCategories().size() < 2) {
            throw new DeleteException("last Category in Product");
        }

        final Category category = categoryFacade.get(categoryId);
        found.getCategories().remove(category);

        final Product saved = service.save(found);
        return mapper.map(saved);
    }

    public ProductDto removePrice(Long priceId, Long productId
    ) {
        final Product found = get(productId);

        if (found.getPrices().size() < 2) {
            throw new DeleteException("last Price in Product");
        }

        final Price price = priceService.get(priceId);
        found.getPrices().remove(price);

        final Product saved = service.save(found);
        return mapper.map(saved);
    }

    public Product get(Long id) {
        return service.find(id);
    }

    private Product get(ProductDto d) {
        return get(d.getId());
    }

    public ProductDto update(ProductDto dto) {
        var m = mapper.merge(dto, get(dto));
        var saved = service.save(m);
        return mapper.map(saved);
    }

    public void delete(Long id) {
        var m = get(id);
        service.delete(m);
    }

    public ProductDto find(Long id) {
        return mapper.map(service.find(id));
    }

    public List<ProductDto> findAll(Pageable pageable) {
        return service.findAll(pageable).stream().map(mapper::map).toList();
    }
}
