package uk.co.sainsburys.interview.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import uk.co.sainsburys.interview.client.model.Product;
import uk.co.sainsburys.interview.client.model.ProductPrices;
import uk.co.sainsburys.interview.response.UnifiedProduct;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
public class ProductService {
    private static final String PRODUCTS_API_URL = 
        "https://s3.eu-west-1.amazonaws.com/hackajob-assets1.p.hackajob/challenges/sainsbury_products/products_v2.json";
    private static final String PRICES_API_URL = 
        "https://s3.eu-west-1.amazonaws.com/hackajob-assets1.p.hackajob/challenges/sainsbury_products/products_price_v2.json";

    private final WebClient webClient;

    public ProductService(WebClient webClient) {
        this.webClient = webClient;
    }

    public List<Product> fetchAllProducts() {
        try {
            Product[] products = webClient.get()
                    .uri(PRODUCTS_API_URL)
                    .retrieve()
                    .bodyToMono(Product[].class)
                    .block();
            return products != null ? Arrays.asList(products) : List.of();
        } catch (Exception e) {
            log.error("Error fetching products from API", e);
            return List.of();
        }
    }

    public List<ProductPrices> fetchAllPrices() {
        try {
            ProductPrices[] prices = webClient.get()
                    .uri(PRICES_API_URL)
                    .retrieve()
                    .bodyToMono(ProductPrices[].class)
                    .block();
            return prices != null ? Arrays.asList(prices) : List.of();
        } catch (Exception e) {
            log.error("Error fetching prices from API", e);
            return List.of();
        }
    }

    public List<UnifiedProduct> getUnifiedProducts(String typeFilter) {
        List<Product> products = fetchAllProducts();
        List<ProductPrices> prices = fetchAllPrices();

        Map<String, ProductPrices> pricesMap = prices.stream()
                .collect(Collectors.toMap(ProductPrices::getProductUid, price -> price));

        return products.stream()
                .map(product -> {
                    ProductPrices price = pricesMap.get(product.getProductUid());

                    Double unitPrice = price != null ? price.getUnitPrice() : product.getUnitPrice();
                    String unitPriceMeasure = price != null ? price.getUnitPriceMeasure() : product.getUnitPriceMeasure();
                    Integer unitPriceMeasureAmount = price != null ? price.getUnitPriceMeasureAmount() : product.getUnitPriceMeasureAmount();

                    return new UnifiedProduct(
                            product.getProductUid(),
                            product.getProductType(),
                            product.getName(),
                            product.getFullUrl(),
                            unitPrice,
                            unitPriceMeasure,
                            unitPriceMeasureAmount
                    );
                })
                .filter(unified -> typeFilter == null || typeFilter.isEmpty() ||
                        unified.productType().equalsIgnoreCase(typeFilter))
                .collect(Collectors.toList());
    }
}