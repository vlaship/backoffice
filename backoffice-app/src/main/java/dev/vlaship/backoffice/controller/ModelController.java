package dev.vlaship.backoffice.controller;

import dev.vlaship.backoffice.model.Product;
import dev.vlaship.backoffice.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PagedModel;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class ModelController {

    private final ProductRepository productRepository;

    @GetMapping("/page")
    ResponseEntity<Page<Product>> page(/*@ModelAttribute */Pageable pageable) {
        var page = productRepository.findAll(pageable);
        return ResponseEntity.ok(page);
    }

    @GetMapping("/page-model")
    ResponseEntity<PagedModel<Product>> pageModel(/*@ModelAttribute */Pageable pageable) {
        var page = productRepository.findAll(pageable);
        return ResponseEntity.ok(new PagedModel<>(page));
    }
}
