package com.reto.backend.financialproductsservice.infrastructure.adapter.in.web.dto;


import com.reto.backend.financialproductsservice.domain.model.aggregates.FinancialProduct;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;


@Mapper(componentModel = "spring")
public interface FinancialProductWebMapper {

    @Mapping(source = "uniqueProductNumber", target = "uniqueProductNumber")
    @Mapping(source = "clientUniqueCode", target = "clientUniqueCode")
    @Mapping(source = "typeProductId", target = "typeProductId")
    @Mapping(source = "name", target = "name")
    @Mapping(source = "balance", target = "balance")
    @Mapping(source = "currency", target = "currency")
    @Mapping(source = "status", target = "status")
    @Mapping(source = "openingDate", target = "openingDate")
    FinancialProductResponse toResponse(FinancialProduct product);
}

