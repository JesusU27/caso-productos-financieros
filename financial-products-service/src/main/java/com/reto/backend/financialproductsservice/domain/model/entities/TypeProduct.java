package com.reto.backend.financialproductsservice.domain.model.entities;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TypeProduct {
    private Long id;
    private String uniqueCode;
    private String name;
    private String description;
    private Boolean active;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;


    public TypeProduct(String uniqueCode, String name, String description,
                       Boolean active) {
        this.uniqueCode = uniqueCode;
        this.name = name;
        this.description = description;
        this.active = active;
    }
}
