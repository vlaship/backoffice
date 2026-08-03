package dev.vlaship.backoffice.controller;

import dev.vlaship.backoffice.api.WarehouseApi;
import dev.vlaship.backoffice.dto.WarehousePage;
import dev.vlaship.backoffice.dto.WarehouseResponse;
import dev.vlaship.backoffice.dto.WarehouseCreateRequest;
import dev.vlaship.backoffice.dto.WarehouseUpdateRequest;
import dev.vlaship.backoffice.facade.WarehouseFacade;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class WarehouseController implements WarehouseApi {

    private final WarehouseFacade facade;

    @Override
    public WarehouseResponse createWarehouse(WarehouseCreateRequest warehouseCreateRequest) {
        return facade.create(warehouseCreateRequest);
    }

    @Override
    public void deleteWarehouse(Long id) {
        facade.delete(id);
    }

    @Override
    public WarehouseResponse getWarehouseById(Long id) {
        return facade.find(id);
    }

    @Override
    public WarehousePage getWarehouses(Integer page, Integer size, List<String> sort) {
        var result = facade.findAll(PageRequest.of(
            page != null ? page : 0,
            size != null ? size : 20,
            parseSort(sort)
        ));
        return new WarehousePage()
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
    public List<WarehouseResponse> getWarehousesByName(String name, List<String> sort) {
        return facade.findAll(name, parseSort(sort));
    }

    @Override
    public List<WarehouseResponse> getWarehousesByProductId(Long productId, List<String> sort) {
        return facade.findAll(productId, parseSort(sort));
    }

    @Override
    public WarehouseResponse updateWarehouse(WarehouseUpdateRequest warehouseUpdateRequest) {
        return facade.update(warehouseUpdateRequest);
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
