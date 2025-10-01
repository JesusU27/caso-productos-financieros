package com.reto.backend.financialproductsservice.infrastructure.adapter.in.web.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateFinancialProductRequest {

    @NotBlank(message = "Client unique code cannot be blank")
    @JsonProperty("client_unique_code")
    private String clientUniqueCode;

    @NotNull(message = "TypeProductId is required")
    @JsonProperty("type_product_id")
    private Long typeProductId;

    @NotBlank(message = "Name cannot be blank")
    private String name;

    @NotNull(message = "Balance is required")
    private BigDecimal balance;

    private String currency;

    @NotNull(message = "Opening date is required")
    @JsonProperty("opening_date")
    private LocalDate openingDate;
}
