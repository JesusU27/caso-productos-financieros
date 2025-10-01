package com.reto.backend.financialproductsservice.infrastructure.adapter.in.web.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FinancialProductResponse {

    @JsonProperty("unique_product_number")
    private String uniqueProductNumber;

    @JsonProperty("client_unique_code")
    private String clientUniqueCode;

    @JsonProperty("type_product_id")
    private Long typeProductId;

    private String name;
    private BigDecimal balance;
    private String currency;
    private String status;

    @JsonProperty("opening_date")
    private LocalDate openingDate;
}