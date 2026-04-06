package uk.co.sai.interview.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import uk.co.sai.interview.response.UnifiedProduct;
import uk.co.sai.interview.service.ProductService;
import java.util.List;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ProductController.class)
class ProductControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ProductService productService;

    @Test
    void getProducts_shouldReturnAllProducts_whenTypeNotProvided() throws Exception {
        List<UnifiedProduct> products = List.of(
                new UnifiedProduct(
                        "6447344",
                        "BASIC",
                        "Sainsbury's Skin on ASC Scottish Salmon Fillets x2 240g",
                        "https://www.sainsburys.co.uk/gol-ui/product/sainsburys-responsibly-sourced-scottish-salmon-fillet-x2-240g",
                        15.63,
                        "kg",
                        1
                ),
                new UnifiedProduct(
                        "3052068",
                        "BASIC",
                        "Lurpak Slightly Salted Spreadable Blend of Butter & Rapeseed Oil 500g",
                        "https://www.sainsburys.co.uk/gol-ui/product/lurpak-slightly-salted-spreadable-500g",
                        7.5,
                        "kg",
                        1
                )
        );

        when(productService.getUnifiedProducts(isNull())).thenReturn(products);

        mockMvc.perform(get("/products"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Type", "application/json"))
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].product_uid").value("6447344"))
                .andExpect(jsonPath("$[0].product_type").value("BASIC"))
                .andExpect(jsonPath("$[0].name").value("Sainsbury's Skin on ASC Scottish Salmon Fillets x2 240g"))
                .andExpect(jsonPath("$[0].full_url").value("https://www.sainsburys.co.uk/gol-ui/product/sainsburys-responsibly-sourced-scottish-salmon-fillet-x2-240g"))
                .andExpect(jsonPath("$[0].unit_price").value(15.63))
                .andExpect(jsonPath("$[0].unit_price_measure").value("kg"))
                .andExpect(jsonPath("$[0].unit_price_measure_amount").value(1));
    }

    @Test
    void getProducts_shouldReturnFilteredProducts_whenTypeProvided() throws Exception {
        List<UnifiedProduct> products = List.of(
                new UnifiedProduct(
                        "7511786",
                        "BASIC2",
                        "Cathedral City Mature Cheddar Cheese 350g",
                        "https://www.sainsburys.co.uk/gol-ui/product/cathedral-city-mature-350g",
                        8.57,
                        "kg",
                        1
                )
        );

        when(productService.getUnifiedProducts(eq("BASIC2"))).thenReturn(products);

        mockMvc.perform(get("/products").param("type", "BASIC2"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Type", "application/json"))
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].product_uid").value("7511786"))
                .andExpect(jsonPath("$[0].product_type").value("BASIC2"))
                .andExpect(jsonPath("$[0].name").value("Cathedral City Mature Cheddar Cheese 350g"))
                .andExpect(jsonPath("$[0].unit_price").value(8.57));
    }

    @Test
    void getProducts_shouldReturnEmptyList_whenNoProductsFound() throws Exception {
        when(productService.getUnifiedProducts(isNull())).thenReturn(List.of());

        mockMvc.perform(get("/products"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(content().json("[]"));
    }

    @Test
    void getProducts_shouldReturnInternalServerError_whenServiceThrowsException() throws Exception {
        doThrow(new RuntimeException("Service error"))
                .when(productService).getUnifiedProducts(isNull());

        mockMvc.perform(get("/products"))
                .andExpect(status().isInternalServerError())
                .andExpect(content().string(""));
    }
}
