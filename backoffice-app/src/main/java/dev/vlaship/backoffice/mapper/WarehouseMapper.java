package dev.vlaship.backoffice.mapper;

import dev.vlaship.backoffice.dto.WarehouseResponse;
import dev.vlaship.backoffice.dto.WarehouseCreateRequest;
import dev.vlaship.backoffice.dto.WarehouseUpdateRequest;
import dev.vlaship.backoffice.domain.Product;
import dev.vlaship.backoffice.domain.Warehouse;
import org.jspecify.annotations.Nullable;
import org.mapstruct.BeanMapping;
import org.mapstruct.Builder;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.MappingTarget;
import org.mapstruct.Named;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(
        componentModel = MappingConstants.ComponentModel.SPRING,
        unmappedTargetPolicy = ReportingPolicy.IGNORE
)
public interface WarehouseMapper {

    @Mapping(target = "products", source = "products", qualifiedByName = "mapProductIds")
    WarehouseResponse toDto(@Nullable Warehouse warehouse);

    @BeanMapping(builder = @Builder(disableBuilder = false))
    @Mapping(target = "products", ignore = true)
    Warehouse toEntity(@Nullable WarehouseCreateRequest dto);

    @Mapping(target = "products", ignore = true)
    void updateEntity(@Nullable WarehouseUpdateRequest dto, @MappingTarget Warehouse warehouse);

    @Named("mapProductIds")
    default List<Long> mapProductIds(java.util.Collection<Product> products) {
        return products.stream().map(Product::getId).toList();
    }
}
