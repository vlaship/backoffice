package dev.vlaship.backoffice.controller;

import dev.vlaship.backoffice.api.ProductApi;
import dev.vlaship.backoffice.dto.ProductPage;
import dev.vlaship.backoffice.dto.ProductResponse;
import dev.vlaship.backoffice.dto.ProductCreateRequest;
import dev.vlaship.backoffice.dto.ProductUpdateRequest;
import dev.vlaship.backoffice.facade.ProductFacade;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequiredArgsConstructor
public class ProductController implements ProductApi {

    private final ProductFacade facade;

    @Override
    public ProductResponse addCategoryToProduct(Long productId, Long categoryId) {
        return facade.addCategory(categoryId, productId);
    }

    @Override
    public ProductResponse addWarehouseToProduct(Long productId, Long warehouseId) {
        return facade.addWarehouse(warehouseId, productId);
    }

    @Override
    public ProductResponse createProduct(ProductCreateRequest productCreateRequest) {
        return facade.create(productCreateRequest);
    }

    @Override
    public void deleteProduct(Long id) {
        facade.delete(id);
    }

    @Override
    public ProductResponse getProductById(Long id) {
        return facade.find(id);
    }

    @Override
    public ProductPage getProducts(Integer page, Integer size, List<String> sort) {
        var result = facade.findAll(PageRequest.of(
            page != null ? page : 0,
            size != null ? size : 20,
            parseSort(sort)
        ));
        return new ProductPage()
            .content(result.getContent())
            .totalElements(result.getTotalElements())
            .totalPages(result.getTotalPages())
            .number(result.getNumber())
            .size(result.getSize())
            .first(result.isFirst())
            .last(result.isLast())
            .numberOfElements(result.getNumberOfElements())
            .empty(result.isEmpty());
    }

    @Override
    public List<ProductResponse> getProductsByCategoryId(Long categoryId, List<String> sort) {
        return facade.findAll(categoryId, parseSort(sort));
    }

    @Override
    public List<ProductResponse> getProductsByName(String name, List<String> sort) {
        return facade.findAll(name, parseSort(sort));
    }

    @Override
    public List<ProductResponse> getProductsByPriceRange(BigDecimal from, BigDecimal to, List<String> sort) {
        return facade.findAllByPriceRange(from, to, parseSort(sort));
    }

    @Override
    public List<ProductResponse> getProductsByWarehouseId(Long warehouseId, List<String> sort) {
        return facade.findAllByWarehouse(warehouseId, parseSort(sort));
    }

    @Override
    public ProductResponse removeCategoryFromProduct(Long productId, Long categoryId) {
        return facade.removeCategory(categoryId, productId);
    }

    @Override
    public ProductResponse removeWarehouseFromProduct(Long productId, Long warehouseId) {
        return facade.removeWarehouse(warehouseId, productId);
    }

    @Override
    public ProductResponse updateProduct(ProductUpdateRequest productUpdateRequest) {
        return facade.update(productUpdateRequest);
    }

    private Sort parseSort(List<String> sort) {
        if (sort == null || sort.isEmpty()) return Sort.unsorted();
        // Rejoin and re-split: Spring MVC may split "field,direction" into ["field","direction"]
        var tokens = String.join(",", sort).split(",");
        var orders = new java.util.ArrayList<Sort.Order>();
        for (var i = 0; i < tokens.length; i++) {
            var field = tokens[i].trim();
            if (field.isBlank()) continue;
            var dir = Sort.Direction.ASC;
            if (i + 1 < tokens.length) {
                var next = tokens[i + 1].trim();
                if (next.equalsIgnoreCase("asc") || next.equalsIgnoreCase("desc")) {
                    dir = next.equalsIgnoreCase("desc") ? Sort.Direction.DESC : Sort.Direction.ASC;
                    i++;
                }
            }
            orders.add(new Sort.Order(dir, field));
        }
        return orders.isEmpty() ? Sort.unsorted() : Sort.by(orders);
    }
}
