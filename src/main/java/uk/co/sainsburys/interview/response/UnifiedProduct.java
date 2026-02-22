package uk.co.sainsburys.interview.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UnifiedProduct {
    @JsonProperty("product_uid")
    private String productUid;

    @JsonProperty("product_type")
    private String productType;

    @JsonProperty("name")
    private String name;

    @JsonProperty("full_url")
    private String fullUrl;

    @JsonProperty("unit_price")
    private Double unitPrice;

    @JsonProperty("unit_price_measure")
    private String unitPriceMeasure;

    @JsonProperty("unit_price_measure_amount")
    private Integer unitPriceMeasureAmount;
}