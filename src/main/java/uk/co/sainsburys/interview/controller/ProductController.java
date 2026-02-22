package uk.co.sainsburys.interview.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import uk.co.sainsburys.interview.response.UnifiedProduct;
import uk.co.sainsburys.interview.service.ProductService;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/products")
public class ProductController {
    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping
    public ResponseEntity<List<UnifiedProduct>> getProducts(
            @RequestParam(value = "type", required = false) String type) {
        try {
            log.info("Fetching products with type filter: {}", type);
            List<UnifiedProduct> products = productService.getUnifiedProducts(type);
            log.info("Successfully retrieved {} products", products.size());
            return ResponseEntity.ok()
                    .header("Content-Type", "application/json")
                    .body(products);
        } catch (Exception e) {
            log.error("Error retrieving products", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}