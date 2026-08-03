package dev.vlaship.backoffice.mapper;

import dev.vlaship.backoffice.dto.CategoryResponse;
import dev.vlaship.backoffice.dto.CategoryCreateRequest;
import dev.vlaship.backoffice.dto.CategoryUpdateRequest;
import dev.vlaship.backoffice.domain.Category;
import dev.vlaship.backoffice.domain.Product;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.MappingTarget;
import org.mapstruct.Named;
import org.mapstruct.ReportingPolicy;
import org.jspecify.annotations.Nullable;

import java.util.List;

@Mapper(
        componentModel = MappingConstants.ComponentModel.SPRING,
        unmappedTargetPolicy = ReportingPolicy.IGNORE
)
public interface CategoryMapper {

    @Mapping(target = "subCategories", source = "subCategories", qualifiedByName = "mapSubCategoryIds")
    @Mapping(target = "products", source = "products", qualifiedByName = "mapProductIds")
    @Mapping(target = "parentId", source = "parent.id")
    CategoryResponse toDto(@Nullable Category category);

    @Mapping(target = "parent", source = "parent")
    @Mapping(target = "name", source = "dto.name")
    @Mapping(target = "products", ignore = true)
    @Mapping(target = "subCategories", ignore = true)
    Category toEntity(@Nullable CategoryCreateRequest dto, @Nullable Category parent);

    @Mapping(target = "parent", source = "parent")
    @Mapping(target = "name", source = "dto.name")
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "products", ignore = true)
    @Mapping(target = "subCategories", ignore = true)
    void updateEntity(@Nullable CategoryUpdateRequest dto, @MappingTarget Category category, @Nullable Category parent);

    @Named("mapSubCategoryIds")
    default List<Long> mapSubCategoryIds(@Nullable List<Category> subCategories) {
        if (subCategories == null) {
            return List.of();
        }
        return subCategories.stream().map(Category::getId).toList();
    }

    @Named("mapProductIds")
    default List<Long> mapProductIds(@Nullable List<Product> products) {
        if (products == null) {
            return List.of();
        }
        return products.stream().map(Product::getId).toList();
    }
}
