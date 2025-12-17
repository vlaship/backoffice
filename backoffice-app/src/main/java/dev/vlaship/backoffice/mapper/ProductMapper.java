package dev.vlaship.backoffice.mapper;

import dev.vlaship.backoffice.dto.ProductDto;
import dev.vlaship.backoffice.dto.ProductCreationDto;
import dev.vlaship.backoffice.model.Category;
import dev.vlaship.backoffice.model.Price;
import dev.vlaship.backoffice.model.Product;
import org.springframework.stereotype.Service;

import java.util.Currency;

@Service
public class ProductMapper {

    public ProductDto map(Product product) {
        var categories = product.getCategories()
                .stream()
                .map(Category::getId)
                .toList();

        var prices = product.getPrices().stream()
                .map(Price::getId)
                .toList();

        return new ProductDto()
                .id(product.getId())
                .name(product.getName())
                .categories(categories)
                .prices(prices);
    }

    public Product map(ProductCreationDto productCreationDto, Category category) {
        var price = Price.builder()
                .amount(productCreationDto.getAmount())
                .currency(Currency.getInstance(productCreationDto.getCurrency().toUpperCase()))
                .build();

        var product = new Product();
        product.setName(productCreationDto.getName());
        product.getPrices().add(price);
        price.setProduct(product);
        product.getCategories().add(category);

        return product;
    }

    public Product merge(ProductDto productDto, Product product) {
        product.setName(productDto.getName());
        return product;
    }

}
