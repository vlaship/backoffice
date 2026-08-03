package dev.vlaship.backoffice.it;

import dev.vlaship.backoffice.domain.Category;
import dev.vlaship.backoffice.repository.CategoryRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class CategoryApiTest extends AbstractIntegrationTest {

    @Autowired
    private CategoryRepository categoryRepository;

    @Test
    void getCategoryById_returnsCategory() throws Exception {
        var category = categoryRepository.save(Category.builder().name("Electronics").build());

        mockMvc.perform(get("/v1/category/{id}", category.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(category.getId()))
                .andExpect(jsonPath("$.name").value("Electronics"));
    }

    @Test
    void getCategories_returnsList() throws Exception {
        categoryRepository.save(Category.builder().name("Electronics").build());
        categoryRepository.save(Category.builder().name("Clothing").build());

        mockMvc.perform(get("/v1/category/list"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(2))
                .andExpect(jsonPath("$.totalElements").value(2))
                .andExpect(jsonPath("$.totalPages").value(1))
                .andExpect(jsonPath("$.number").value(0))
                .andExpect(jsonPath("$.first").value(true))
                .andExpect(jsonPath("$.last").value(true));
    }

    @Test
    void getCategories_withPageSize1_returnsFirstPage() throws Exception {
        categoryRepository.save(Category.builder().name("Electronics").build());
        categoryRepository.save(Category.builder().name("Clothing").build());
        categoryRepository.save(Category.builder().name("Sports").build());

        mockMvc.perform(get("/v1/category/list")
                        .param("page", "0")
                        .param("size", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(2))
                .andExpect(jsonPath("$.totalElements").value(3))
                .andExpect(jsonPath("$.totalPages").value(2))
                .andExpect(jsonPath("$.last").value(false));
    }

    @Test
    void getCategoryByName_withSort_returnsSortedByName() throws Exception {
        categoryRepository.save(Category.builder().name("Category B").build());
        categoryRepository.save(Category.builder().name("Category A").build());

        mockMvc.perform(get("/v1/category/name/{name}", "Category")
                        .param("sort", "name,asc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].name").value("Category A"))
                .andExpect(jsonPath("$[1].name").value("Category B"));
    }

    @Test
    void getCategoryByName_returnsMatchingCategories() throws Exception {
        categoryRepository.save(Category.builder().name("Electronics").build());
        categoryRepository.save(Category.builder().name("Electric Cars").build());
        categoryRepository.save(Category.builder().name("Clothing").build());

        mockMvc.perform(get("/v1/category/name/{name}", "Electr"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void createCategory_returnsCreated() throws Exception {
        mockMvc.perform(post("/v1/category/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Electronics"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Electronics"));
    }

    @Test
    void createCategory_withParent_returnsCreated() throws Exception {
        var parent = categoryRepository.save(Category.builder().name("Root").build());

        mockMvc.perform(post("/v1/category/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Sub","parentId":%d}
                                """.formatted(parent.getId())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Sub"))
                .andExpect(jsonPath("$.parentId").value(parent.getId()));
    }

    @Test
    void updateCategory_returnsUpdated() throws Exception {
        var category = categoryRepository.save(Category.builder().name("Electronics").build());

        mockMvc.perform(put("/v1/category/update")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"id":%d,"name":"Updated Electronics"}
                                """.formatted(category.getId())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Updated Electronics"));
    }

    @Test
    void deleteCategory_deletesSuccessfully() throws Exception {
        var category = categoryRepository.save(Category.builder().name("Electronics").build());

        mockMvc.perform(delete("/v1/category/delete/{id}", category.getId()))
                .andExpect(status().isNoContent());
    }
}
