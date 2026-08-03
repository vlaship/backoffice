package dev.vlaship.backoffice.mapper;

import dev.vlaship.backoffice.dto.ProductResponse;
import dev.vlaship.backoffice.dto.ProductCreateRequest;
import dev.vlaship.backoffice.dto.ProductUpdateRequest;
import dev.vlaship.backoffice.domain.Category;
import dev.vlaship.backoffice.domain.Product;
import dev.vlaship.backoffice.domain.Warehouse;
import org.jspecify.annotations.Nullable;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.MappingTarget;
import org.mapstruct.Named;
import org.mapstruct.ReportingPolicy;

import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Mapper(
        componentModel = MappingConstants.ComponentModel.SPRING,
        unmappedTargetPolicy = ReportingPolicy.IGNORE
)
public interface ProductMapper {

    @Mapping(target = "categories", source = "categories", qualifiedByName = "mapCategoryIds")
    @Mapping(target = "warehouses", source = "warehouses", qualifiedByName = "mapWarehouseIds")
    ProductResponse toDto(@Nullable Product product);

    @Named("mapCategoryIds")
    default List<Long> mapCategoryIds(Collection<Category> categories) {
        return categories.stream().map(Category::getId).toList();
    }

    @Named("mapWarehouseIds")
    default List<Long> mapWarehouseIds(Collection<Warehouse> warehouses) {
        return warehouses.stream().map(Warehouse::getId).toList();
    }

    default Product toEntity(ProductCreateRequest dto, Category category) {
        return Product.builder()
                .name(dto.getName())
                .price(dto.getPrice())
                .categories(new HashSet<>(Set.of(category)))
                .build();
    }

    @Mapping(target = "warehouses", ignore = true)
    @Mapping(target = "categories", ignore = true)
    void updateEntity(@Nullable ProductUpdateRequest dto, @MappingTarget Product product);
}
