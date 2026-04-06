package uk.co.sai.interview.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;
import uk.co.sai.interview.client.model.Product;
import uk.co.sai.interview.client.model.ProductPrices;
import uk.co.sai.interview.response.UnifiedProduct;
import java.util.List;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.when;


@ExtendWith(MockitoExtension.class)
@SuppressWarnings({"unchecked", "rawtypes"})
class ProductServiceTest {

    @InjectMocks
    private ProductService productService;

    @Mock
    private WebClient webClient;
    @Mock
    private WebClient.RequestHeadersUriSpec requestHeadersUriSpec;
    @Mock
    private WebClient.RequestHeadersSpec requestHeadersSpec;
    @Mock
    private WebClient.ResponseSpec responseSpec;

    private void mockWebClientChain() {
        when(webClient.get()).thenReturn(requestHeadersUriSpec);
        when(requestHeadersUriSpec.uri(anyString())).thenReturn(requestHeadersSpec);
        when(requestHeadersSpec.retrieve()).thenReturn(responseSpec);
    }

    @Test
    void fetchAllProducts_shouldReturnProducts_whenApiSucceeds() {
        mockWebClientChain();
        Product product = new Product();
        product.setProductUid("1");
        product.setName("Apple");

        when(responseSpec.bodyToMono(Product[].class)).thenReturn(Mono.just(new Product[]{product}));

        List<Product> result = productService.fetchAllProducts();

        assertEquals(1, result.size());
        assertEquals("Apple", result.getFirst().getName());
    }

    @Test
    void fetchAllProducts_shouldReturnEmptyList_whenExceptionOccurs() {
        when(webClient.get()).thenThrow(new RuntimeException("API error"));

        List<Product> result = productService.fetchAllProducts();

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void getUnifiedProducts_shouldMergePriceData_whenMatchingPriceExists() {
        Product product = new Product();
        product.setProductUid("1");
        product.setProductType("Fruit");
        product.setName("Apple");
        product.setFullUrl("url1");
        product.setUnitPrice(5.0);
        product.setUnitPriceMeasure("kg");
        product.setUnitPriceMeasureAmount(1);

        ProductPrices price = new ProductPrices();
        price.setProductUid("1");
        price.setUnitPrice(10.0);
        price.setUnitPriceMeasure("pack");
        price.setUnitPriceMeasureAmount(2);

        ProductService spyService = spy(productService);
        doReturn(List.of(product)).when(spyService).fetchAllProducts();
        doReturn(List.of(price)).when(spyService).fetchAllPrices();

        List<UnifiedProduct> result = spyService.getUnifiedProducts(null);

        assertEquals(1, result.size());
        assertEquals(10.0, result.getFirst().unitPrice());
        assertEquals("pack", result.getFirst().unitPriceMeasure());
        assertEquals(2, result.getFirst().unitPriceMeasureAmount());
    }

    @Test
    void getUnifiedProducts_shouldUseProductData_whenPriceNotFound() {
        Product product = new Product();
        product.setProductUid("1");
        product.setProductType("Fruit");
        product.setName("Apple");
        product.setFullUrl("url1");
        product.setUnitPrice(5.0);
        product.setUnitPriceMeasure("kg");
        product.setUnitPriceMeasureAmount(1);

        ProductService spyService = spy(productService);
        doReturn(List.of(product)).when(spyService).fetchAllProducts();
        doReturn(List.of()).when(spyService).fetchAllPrices();

        List<UnifiedProduct> result = spyService.getUnifiedProducts(null);

        assertEquals(1, result.size());
        assertEquals(5.0, result.getFirst().unitPrice());
        assertEquals("kg", result.getFirst().unitPriceMeasure());
        assertEquals(1, result.getFirst().unitPriceMeasureAmount());
    }

    @Test
    void getUnifiedProducts_shouldFilterByType() {
        Product product1 = new Product();
        product1.setProductUid("1");
        product1.setProductType("Fruit");
        product1.setName("Apple");

        Product product2 = new Product();
        product2.setProductUid("2");
        product2.setProductType("Vegetable");
        product2.setName("Carrot");

        ProductService spyService = spy(productService);
        doReturn(List.of(product1, product2)).when(spyService).fetchAllProducts();
        doReturn(List.of()).when(spyService).fetchAllPrices();

        List<UnifiedProduct> result = spyService.getUnifiedProducts("fruit");

        assertEquals(1, result.size());
        assertEquals("Apple", result.getFirst().name());
    }

    @Test
    void fetchAllPrices_shouldReturnPrices_whenApiSucceeds() {
        mockWebClientChain();
        ProductPrices price = new ProductPrices();
        price.setProductUid("1");
        price.setUnitPrice(10.0);

        when(responseSpec.bodyToMono(ProductPrices[].class)).thenReturn(Mono.just(new ProductPrices[]{price}));

        List<ProductPrices> result = productService.fetchAllPrices();

        assertEquals(1, result.size());
        assertEquals("1", result.getFirst().getProductUid());
    }

    @Test
    void fetchAllPrices_shouldReturnEmptyList_whenExceptionOccurs() {
        when(webClient.get()).thenThrow(new RuntimeException("API error"));

        List<ProductPrices> result = productService.fetchAllPrices();

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }
}