package com.reto.backend.bffservice.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class ProductResponse {

    @JsonProperty("unique_product_number")
    private String uniqueProductNumber;

    @JsonProperty("client_unique_code")
    private String clientUniqueCode;

    @JsonProperty("type_product_id")
    private Integer typeProductId;

    @JsonProperty("opening_date")
    private String openingDate;

    @JsonProperty("name")
    private String productName;

    @JsonProperty("balance")
    private Long balance;

    @JsonProperty("currency")
    private String currency;

    @JsonProperty("status")
    private String status;
}
