package uk.co.sainsburys.interview.client.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProductPrices {
    @JsonProperty("product_uid")
    private String productUid;

    @JsonProperty("unit_price")
    private Double unitPrice;

    @JsonProperty("unit_price_measure")
    private String unitPriceMeasure;

    @JsonProperty("unit_price_measure_amount")
    private Integer unitPriceMeasureAmount;
}