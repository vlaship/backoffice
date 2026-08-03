package dev.vlaship.backoffice.it;

import dev.vlaship.backoffice.domain.Category;
import dev.vlaship.backoffice.domain.Product;
import dev.vlaship.backoffice.domain.Warehouse;
import dev.vlaship.backoffice.repository.CategoryRepository;
import dev.vlaship.backoffice.repository.ProductRepository;
import dev.vlaship.backoffice.repository.WarehouseRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;

import java.math.BigDecimal;
import java.util.LinkedHashSet;
import java.util.Set;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class ProductApiTest extends AbstractIntegrationTest {

    @Autowired
    private ProductRepository productRepository;
    @Autowired
    private CategoryRepository categoryRepository;
    @Autowired
    private WarehouseRepository warehouseRepository;

    @Test
    void getProductById_returnsProduct() throws Exception {
        var product = productRepository.save(Product.builder().name("Test Product").price(BigDecimal.TEN).build());

        mockMvc.perform(get("/v1/product/{id}", product.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(product.getId()))
                .andExpect(jsonPath("$.name").value("Test Product"));
    }

    @Test
    void getProducts_returnsList() throws Exception {
        productRepository.save(Product.builder().name("Product 1").price(BigDecimal.TEN).build());
        productRepository.save(Product.builder().name("Product 2").price(BigDecimal.valueOf(20)).build());

        mockMvc.perform(get("/v1/product/list"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(2))
                .andExpect(jsonPath("$.totalElements").value(2))
                .andExpect(jsonPath("$.totalPages").value(1))
                .andExpect(jsonPath("$.number").value(0))
                .andExpect(jsonPath("$.first").value(true))
                .andExpect(jsonPath("$.last").value(true));
    }

    @Test
    void getProducts_withPageSize1_returnsFirstPageOnly() throws Exception {
        productRepository.save(Product.builder().name("Product A").price(BigDecimal.TEN).build());
        productRepository.save(Product.builder().name("Product B").price(BigDecimal.valueOf(20)).build());
        productRepository.save(Product.builder().name("Product C").price(BigDecimal.valueOf(30)).build());

        mockMvc.perform(get("/v1/product/list")
                        .param("page", "0")
                        .param("size", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.totalElements").value(3))
                .andExpect(jsonPath("$.totalPages").value(3))
                .andExpect(jsonPath("$.first").value(true))
                .andExpect(jsonPath("$.last").value(false));
    }

    @Test
    void getProducts_withSortDesc_returnsHighestPriceFirst() throws Exception {
        productRepository.save(Product.builder().name("Cheap").price(BigDecimal.valueOf(10)).build());
        productRepository.save(Product.builder().name("Expensive").price(BigDecimal.valueOf(999)).build());
        productRepository.save(Product.builder().name("Mid").price(BigDecimal.valueOf(50)).build());

        mockMvc.perform(get("/v1/product/list")
                        .param("sort", "price,desc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].name").value("Expensive"))
                .andExpect(jsonPath("$.content[2].name").value("Cheap"));
    }

    @Test
    void getProductsByName_withSort_returnsSortedByPriceDesc() throws Exception {
        productRepository.save(Product.builder().name("Apple iPhone").price(BigDecimal.valueOf(999)).build());
        productRepository.save(Product.builder().name("Apple MacBook").price(BigDecimal.valueOf(1999)).build());

        mockMvc.perform(get("/v1/product/name/{name}", "Apple")
                        .param("sort", "price,desc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].name").value("Apple MacBook"))
                .andExpect(jsonPath("$[1].name").value("Apple iPhone"));
    }

    @Test
    void getProductsByName_returnsMatching() throws Exception {
        productRepository.save(Product.builder().name("Apple iPhone").price(BigDecimal.valueOf(999)).build());
        productRepository.save(Product.builder().name("Apple MacBook").price(BigDecimal.valueOf(1999)).build());
        productRepository.save(Product.builder().name("Samsung Galaxy").price(BigDecimal.valueOf(799)).build());

        mockMvc.perform(get("/v1/product/name/{name}", "Apple"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void getProductsByPriceRange_returnsMatching() throws Exception {
        productRepository.save(Product.builder().name("Cheap").price(BigDecimal.valueOf(10)).build());
        productRepository.save(Product.builder().name("Mid").price(BigDecimal.valueOf(50)).build());
        productRepository.save(Product.builder().name("Expensive").price(BigDecimal.valueOf(200)).build());

        mockMvc.perform(get("/v1/product/price")
                        .param("from", "20")
                        .param("to", "100"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].name").value("Mid"));
    }

    @Test
    void getProductsByCategoryId_returnsMatching() throws Exception {
        var category = categoryRepository.save(Category.builder().name("Electronics").build());
        var product = productRepository.save(Product.builder()
                .name("Laptop")
                .price(BigDecimal.valueOf(1200))
                .categories(new LinkedHashSet<>(Set.of(category)))
                .build());
        productRepository.save(Product.builder().name("Chair").price(BigDecimal.valueOf(100)).build());

        mockMvc.perform(get("/v1/product/category/{categoryId}", category.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(product.getId()));
    }

    @Test
    void getProductsByWarehouseId_returnsMatching() throws Exception {
        var warehouse = warehouseRepository.save(Warehouse.builder().name("W1").location("Loc 1").build());
        var product = productRepository.save(Product.builder()
                .name("Laptop")
                .price(BigDecimal.valueOf(1200))
                .warehouses(new LinkedHashSet<>(Set.of(warehouse)))
                .build());
        productRepository.save(Product.builder().name("Chair").price(BigDecimal.valueOf(100)).build());

        mockMvc.perform(get("/v1/product/warehouse/{warehouseId}", warehouse.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(product.getId()));
    }

    @Test
    void createProduct_returnsCreated() throws Exception {
        var category = categoryRepository.save(Category.builder().name("Electronics").build());

        mockMvc.perform(post("/v1/product/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Laptop","price":1299.99,"categoryId":%d}
                                """.formatted(category.getId())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Laptop"))
                .andExpect(jsonPath("$.price").value(1299.99));
    }

    @Test
    void updateProduct_returnsUpdated() throws Exception {
        var product = productRepository.save(Product.builder().name("Old Name").price(BigDecimal.TEN).build());

        mockMvc.perform(put("/v1/product/update")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"id":%d,"name":"New Name","price":99.99}
                                """.formatted(product.getId())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("New Name"));
    }

    @Test
    void deleteProduct_deletesSuccessfully() throws Exception {
        var product = productRepository.save(Product.builder().name("Product").price(BigDecimal.TEN).build());

        mockMvc.perform(delete("/v1/product/delete/{id}", product.getId()))
                .andExpect(status().isNoContent());
    }

    @Test
    void addCategoryToProduct_returnsUpdatedProduct() throws Exception {
        var product = productRepository.save(Product.builder().name("Laptop").price(BigDecimal.valueOf(1200)).build());
        var category = categoryRepository.save(Category.builder().name("Electronics").build());

        mockMvc.perform(put("/v1/product/{productId}/add/category/{categoryId}", product.getId(), category.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.categories.length()").value(1));
    }

    @Test
    void addWarehouseToProduct_returnsUpdatedProduct() throws Exception {
        var product = productRepository.save(Product.builder().name("Laptop").price(BigDecimal.valueOf(1200)).build());
        var warehouse = warehouseRepository.save(Warehouse.builder().name("W1").location("Loc 1").build());

        mockMvc.perform(put("/v1/product/{productId}/add/warehouse/{warehouseId}", product.getId(), warehouse.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.warehouses.length()").value(1));
    }

    @Test
    void removeCategoryFromProduct_returnsUpdatedProduct() throws Exception {
        var cat1 = categoryRepository.save(Category.builder().name("Cat1").build());
        var cat2 = categoryRepository.save(Category.builder().name("Cat2").build());
        var product = productRepository.save(Product.builder()
                .name("Laptop")
                .price(BigDecimal.valueOf(1200))
                .categories(new LinkedHashSet<>(Set.of(cat1, cat2)))
                .build());

        mockMvc.perform(put("/v1/product/{productId}/remove/category/{categoryId}", product.getId(), cat1.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.categories.length()").value(1));
    }

    @Test
    void removeWarehouseFromProduct_returnsUpdatedProduct() throws Exception {
        var warehouse = warehouseRepository.save(Warehouse.builder().name("W1").location("Loc 1").build());
        var product = productRepository.save(Product.builder()
                .name("Laptop")
                .price(BigDecimal.valueOf(1200))
                .warehouses(new LinkedHashSet<>(Set.of(warehouse)))
                .build());

        mockMvc.perform(put("/v1/product/{productId}/remove/warehouse/{warehouseId}", product.getId(), warehouse.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.warehouses.length()").value(0));
    }
}
