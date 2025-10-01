package com.reto.backend.financialproductsservice.domain.model.aggregates;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FinancialProduct {
    private Long id;
    private String clientUniqueCode;
    private String uniqueProductNumber;
    private Long typeProductId;
    private String name;
    private BigDecimal balance;
    private String currency;
    private String status; // ACTIVE
    private LocalDate openingDate;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public FinancialProduct(String clientUniqueCode, String uniqueProductNumber, Long typeProductId,
                            String name, BigDecimal balance, String currency, String status, LocalDate openingDate) {
        this.clientUniqueCode = clientUniqueCode;
        this.uniqueProductNumber = uniqueProductNumber;
        this.typeProductId = typeProductId;
        this.name = name;
        this.balance = balance;
        this.currency = currency;
        this.status = status;
        this.openingDate = openingDate;
    }


}
