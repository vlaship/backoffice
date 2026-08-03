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
import java.util.Set;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class WarehouseApiTest extends AbstractIntegrationTest {

    @Autowired
    private WarehouseRepository warehouseRepository;
    @Autowired
    private ProductRepository productRepository;
    @Autowired
    private CategoryRepository categoryRepository;

    @Test
    void getWarehouseById_returnsWarehouse() throws Exception {
        var warehouse = warehouseRepository.save(Warehouse.builder()
                .name("Main Warehouse")
                .location("123 Storage St")
                .build());

        mockMvc.perform(get("/v1/warehouse/{id}", warehouse.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(warehouse.getId()))
                .andExpect(jsonPath("$.name").value("Main Warehouse"))
                .andExpect(jsonPath("$.location").value("123 Storage St"));
    }

    @Test
    void getWarehouses_returnsList() throws Exception {
        warehouseRepository.save(Warehouse.builder().name("W1").location("Location 1").build());
        warehouseRepository.save(Warehouse.builder().name("W2").location("Location 2").build());

        mockMvc.perform(get("/v1/warehouse/list"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(2))
                .andExpect(jsonPath("$.totalElements").value(2))
                .andExpect(jsonPath("$.totalPages").value(1))
                .andExpect(jsonPath("$.number").value(0))
                .andExpect(jsonPath("$.first").value(true))
                .andExpect(jsonPath("$.last").value(true));
    }

    @Test
    void getWarehouses_withPageSize1_returnsFirstPage() throws Exception {
        warehouseRepository.save(Warehouse.builder().name("W1").location("Loc 1").build());
        warehouseRepository.save(Warehouse.builder().name("W2").location("Loc 2").build());
        warehouseRepository.save(Warehouse.builder().name("W3").location("Loc 3").build());

        mockMvc.perform(get("/v1/warehouse/list")
                        .param("page", "1")
                        .param("size", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.totalElements").value(3))
                .andExpect(jsonPath("$.number").value(1))
                .andExpect(jsonPath("$.last").value(true));
    }

    @Test
    void getWarehousesByName_withSort_returnsSortedByName() throws Exception {
        warehouseRepository.save(Warehouse.builder().name("Main Warehouse B").location("Loc B").build());
        warehouseRepository.save(Warehouse.builder().name("Main Warehouse A").location("Loc A").build());

        mockMvc.perform(get("/v1/warehouse/name/{name}", "Main")
                        .param("sort", "name,asc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].name").value("Main Warehouse A"))
                .andExpect(jsonPath("$[1].name").value("Main Warehouse B"));
    }

    @Test
    void getWarehousesByName_returnsMatching() throws Exception {
        warehouseRepository.save(Warehouse.builder().name("Main Warehouse").location("Location 1").build());
        warehouseRepository.save(Warehouse.builder().name("Main Storage").location("Location 2").build());
        warehouseRepository.save(Warehouse.builder().name("Depot").location("Location 3").build());

        mockMvc.perform(get("/v1/warehouse/name/{name}", "Main"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void getWarehousesByProductId_returnsMatching() throws Exception {
        var category = categoryRepository.save(Category.builder().name("Cat").build());
        var warehouse = warehouseRepository.save(Warehouse.builder().name("W1").location("Loc 1").build());
        var product = productRepository.save(Product.builder()
                .name("Prod")
                .price(BigDecimal.TEN)
                .warehouses(Set.of(warehouse))
                .build());

        mockMvc.perform(get("/v1/warehouse/product/{productId}", product.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].name").value("W1"));
    }

    @Test
    void createWarehouse_returnsCreated() throws Exception {
        mockMvc.perform(post("/v1/warehouse/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"New Warehouse","location":"456 Storage Ave"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("New Warehouse"))
                .andExpect(jsonPath("$.location").value("456 Storage Ave"));
    }

    @Test
    void updateWarehouse_returnsUpdated() throws Exception {
        var warehouse = warehouseRepository.save(Warehouse.builder().name("Old Name").location("Old Location").build());

        mockMvc.perform(put("/v1/warehouse/update")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"id":%d,"name":"New Name","location":"New Location"}
                                """.formatted(warehouse.getId())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("New Name"))
                .andExpect(jsonPath("$.location").value("New Location"));
    }

    @Test
    void deleteWarehouse_deletesSuccessfully() throws Exception {
        var warehouse = warehouseRepository.save(Warehouse.builder().name("W1").location("Loc 1").build());

        mockMvc.perform(delete("/v1/warehouse/delete/{id}", warehouse.getId()))
                .andExpect(status().isNoContent());
    }
}
