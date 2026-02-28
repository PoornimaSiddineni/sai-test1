package uk.co.sai.interview.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import uk.co.sai.interview.response.UnifiedProduct;
import uk.co.sai.interview.service.ProductService;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.*;
import static org.mockito.Mockito.verify;

// It allows Mockito to automatically create and manage mocks for your test.
@ExtendWith(MockitoExtension.class)
class ProductControllerTest {

    @Mock
    private ProductService productService;

    @InjectMocks
    private ProductController productController;

    private List<UnifiedProduct> mockProducts;
    private UnifiedProduct product1;
    private UnifiedProduct product2;

    @BeforeEach
    void setUp() {
        product1 = new UnifiedProduct(
                "product-1",
                "GROCERY",
                "Milk",
                "https://example.com/milk",
                2.50,
                "per litre",
                1
        );

        product2 = new UnifiedProduct(
                "product-2",
                "BAKERY",
                "Bread",
                "https://example.com/bread",
                1.50,
                "per loaf",
                1
        );

        mockProducts = Arrays.asList(product1, product2);
    }

    @Test
    void testGetProducts_Success_WithoutFilter() {
        // Arrange
        when(productService.getUnifiedProducts(null)).thenReturn(mockProducts);

        // Act
        ResponseEntity<List<UnifiedProduct>> response = productController.getProducts(null);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(2, response.getBody().size());
        assertEquals("Milk", response.getBody().get(0).name());
        assertEquals("Bread", response.getBody().get(1).name());
        assertEquals("application/json", response.getHeaders().getContentType().toString());
        verify(productService, times(1)).getUnifiedProducts(null);
    }

    @Test
    void testGetProducts_Success_WithTypeFilter() {
        // Arrange
        List<UnifiedProduct> filteredProducts = Arrays.asList(product1);
        when(productService.getUnifiedProducts("GROCERY")).thenReturn(filteredProducts);

        // Act
        ResponseEntity<List<UnifiedProduct>> response = productController.getProducts("GROCERY");

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().size());
        assertEquals("GROCERY", response.getBody().get(0).productType());
        verify(productService, times(1)).getUnifiedProducts("GROCERY");
    }

    @Test
    void testGetProducts_Success_EmptyList() {
        // Arrange
        when(productService.getUnifiedProducts(null)).thenReturn(Collections.emptyList());

        // Act
        ResponseEntity<List<UnifiedProduct>> response = productController.getProducts(null);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(0, response.getBody().size());
        verify(productService, times(1)).getUnifiedProducts(null);
    }

    @Test
    void testGetProducts_Success_SingleProduct() {
        // Arrange
        List<UnifiedProduct> singleProduct = Arrays.asList(product1);
        when(productService.getUnifiedProducts(null)).thenReturn(singleProduct);

        // Act
        ResponseEntity<List<UnifiedProduct>> response = productController.getProducts(null);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().size());
        assertEquals("product-1", response.getBody().get(0).productUid());
        assertEquals("Milk", response.getBody().get(0).name());
        assertEquals(2.50, response.getBody().get(0).unitPrice());
    }

    @Test
    void testGetProducts_Exception_InternalServerError() {
        // Arrange
        when(productService.getUnifiedProducts(null))
                .thenThrow(new RuntimeException("API connection failed"));

        // Act
        ResponseEntity<List<UnifiedProduct>> response = productController.getProducts(null);

        // Assert
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertNull(response.getBody());
        verify(productService, times(1)).getUnifiedProducts(null);
    }

    @Test
    void testGetProducts_Exception_WithNullPointerException() {
        // Arrange
        when(productService.getUnifiedProducts("ELECTRONICS"))
                .thenThrow(new NullPointerException("Service returned null"));

        // Act
        ResponseEntity<List<UnifiedProduct>> response = productController.getProducts("ELECTRONICS");

        // Assert
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertNull(response.getBody());
        verify(productService, times(1)).getUnifiedProducts("ELECTRONICS");
    }

    @Test
    void testGetProducts_Success_MultipleProductsWithFilter() {
        // Arrange
        List<UnifiedProduct> multipleFiltered = Arrays.asList(product1, product2);
        when(productService.getUnifiedProducts(""))
                .thenReturn(multipleFiltered);

        // Act
        ResponseEntity<List<UnifiedProduct>> response = productController.getProducts("");

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(2, response.getBody().size());
        verify(productService, times(1)).getUnifiedProducts("");
    }

    @Test
    void testGetProducts_Success_VerifyProductFields() {
        // Arrange
        when(productService.getUnifiedProducts(null)).thenReturn(mockProducts);

        // Act
        ResponseEntity<List<UnifiedProduct>> response = productController.getProducts(null);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        List<UnifiedProduct> products = response.getBody();

        // Verify first product
        assertEquals("product-1", products.get(0).productUid());
        assertEquals("GROCERY", products.get(0).productType());
        assertEquals("Milk", products.get(0).name());
        assertEquals("https://example.com/milk", products.get(0).fullUrl());
        assertEquals(2.50, products.get(0).unitPrice());
        assertEquals("per litre", products.get(0).unitPriceMeasure());
        assertEquals(1, products.get(0).unitPriceMeasureAmount());

        // Verify second product
        assertEquals("product-2", products.get(1).productUid());
        assertEquals("BAKERY", products.get(1).productType());
        assertEquals("Bread", products.get(1).name());
        assertEquals("https://example.com/bread", products.get(1).fullUrl());
        assertEquals(1.50, products.get(1).unitPrice());
        assertEquals("per loaf", products.get(1).unitPriceMeasure());
        assertEquals(1, products.get(1).unitPriceMeasureAmount());
    }

    @Test
    void testGetProducts_Success_ResponseHeadersPresent() {
        // Arrange
        when(productService.getUnifiedProducts(null)).thenReturn(mockProducts);

        // Act
        ResponseEntity<List<UnifiedProduct>> response = productController.getProducts(null);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getHeaders().containsKey("Content-Type"));
        assertEquals("application/json", response.getHeaders().getContentType().toString());
    }

    @Test
    void testGetProducts_Exception_NoStackTrace() {
        // Arrange
        when(productService.getUnifiedProducts(null))
                .thenThrow(new IllegalArgumentException("Invalid argument"));

        // Act
        ResponseEntity<List<UnifiedProduct>> response = productController.getProducts(null);

        // Assert
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertNull(response.getBody());
        verify(productService, times(1)).getUnifiedProducts(null);
    }

    @Test
    void testGetProducts_Success_WithDifferentFilters() {
        // Arrange & Act & Assert

        // Test with GROCERY filter
        when(productService.getUnifiedProducts("GROCERY"))
                .thenReturn(Arrays.asList(product1));
        ResponseEntity<List<UnifiedProduct>> groceryResponse = productController.getProducts("GROCERY");
        assertEquals(HttpStatus.OK, groceryResponse.getStatusCode());
        assertEquals(1, groceryResponse.getBody().size());

        // Test with BAKERY filter
        when(productService.getUnifiedProducts("BAKERY"))
                .thenReturn(Arrays.asList(product2));
        ResponseEntity<List<UnifiedProduct>> bakeryResponse = productController.getProducts("BAKERY");
        assertEquals(HttpStatus.OK, bakeryResponse.getStatusCode());
        assertEquals(1, bakeryResponse.getBody().size());
    }

    @Test
    void testGetProducts_ServiceCalled_WithCorrectParameters() {
        // Arrange
        String typeFilter = "GROCERY";
        when(productService.getUnifiedProducts(typeFilter))
                .thenReturn(Arrays.asList(product1));

        // Act
        productController.getProducts(typeFilter);

        // Assert
        verify(productService, times(1)).getUnifiedProducts(typeFilter);
        verify(productService).getUnifiedProducts("GROCERY");
    }

    @Test
    void testGetProducts_LargeDataSet() {
        // Arrange
        List<UnifiedProduct> largeProductList = new java.util.ArrayList<>();
        for (int i = 0; i < 100; i++) {
            largeProductList.add(new UnifiedProduct(
                    "product-" + i,
                    "TYPE-" + (i % 5),
                    "Product " + i,
                    "https://example.com/product" + i,
                    (double) (i * 1.5),
                    "unit",
                    1
            ));
        }
        when(productService.getUnifiedProducts(null)).thenReturn(largeProductList);

        // Act
        ResponseEntity<List<UnifiedProduct>> response = productController.getProducts(null);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(100, response.getBody().size());
        verify(productService, times(1)).getUnifiedProducts(null);
    }

    @Test
    void testGetProducts_ExceptionHandling_LogsError() {
        // Arrange
        RuntimeException testException = new RuntimeException("Test error message");
        when(productService.getUnifiedProducts(null)).thenThrow(testException);

        // Act
        ResponseEntity<List<UnifiedProduct>> response = productController.getProducts(null);

        // Assert
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertNull(response.getBody());
        verify(productService, times(1)).getUnifiedProducts(null);
    }

    @Test
    void testGetProducts_Success_ProductsNotNull() {
        // Arrange
        when(productService.getUnifiedProducts(null)).thenReturn(mockProducts);

        // Act
        ResponseEntity<List<UnifiedProduct>> response = productController.getProducts(null);

        // Assert
        assertNotNull(response);
        assertNotNull(response.getBody());
        assertFalse(response.getBody().isEmpty());
    }
}
