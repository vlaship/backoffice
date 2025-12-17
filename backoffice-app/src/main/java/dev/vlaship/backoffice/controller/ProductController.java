package dev.vlaship.backoffice.controller;

import dev.vlaship.backoffice.api.ProductApi;
import lombok.RequiredArgsConstructor;
import dev.vlaship.backoffice.dto.PriceDto;
import dev.vlaship.backoffice.dto.ProductDto;
import dev.vlaship.backoffice.dto.ProductCreationDto;
import dev.vlaship.backoffice.facade.ProductFacade;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class ProductController implements ProductApi {

    private final ProductFacade facade;

    @Override
    public ProductDto addCategoryToProduct(Long productId, Long categoryId) {
        return facade.add(categoryId, productId);
    }

    @Override
    public ProductDto addPriceToProduct(Long productId, PriceDto priceDto) {
        return facade.add(priceDto, productId);
    }

    @Override
    public ProductDto createProduct(ProductCreationDto productCreationDto) {
        return facade.create(productCreationDto);
    }

    @Override
    public void deleteProduct(Long id) {
        facade.delete(id);
    }

    @Override
    public ProductDto getProductById(Long id) {
        return facade.find(id);
    }

    @Override
    public List<ProductDto> getProducts(Pageable pageable) {
        return facade.findAll(pageable);
    }

    @Override
    public List<ProductDto> getProductsByCategoryId(Long categoryId, Pageable pageable) {
        return facade.findAll(categoryId, pageable);
    }

    @Override
    public List<ProductDto> getProductsByName(String name, Pageable pageable) {
        return facade.findAll(name, pageable);
    }

    @Override
    public List<ProductDto> getProductsByPrice(Pageable pageable, PriceDto priceDto) {
        return null;
    }

    @Override
    public ProductDto removeCategoryFromProduct(Long productId, Long categoryId) {
        return facade.removeCategory(categoryId, productId);
    }

    @Override
    public ProductDto removePriceFromProduct(Long productId, Long priceId) {
        return facade.removePrice(priceId, productId);
    }

    @Override
    public ProductDto updateProduct(ProductDto productDto) {
        return facade.update(productDto);
    }
}
