package com.reto.backend.financialproductsservice.infrastructure.adapter.out.persistence;


import com.reto.backend.financialproductsservice.domain.model.aggregates.FinancialProduct;
import com.reto.backend.financialproductsservice.infrastructure.adapter.out.persistence.entity.FinancialProductEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface FinancialProductMapper {

    @Mapping(source = "clientUniqueCode", target = "clientUniqueCode")
    @Mapping(source = "uniqueProductNumber", target = "uniqueProductNumber")
    @Mapping(source = "typeProductId", target = "typeProductId")
    @Mapping(source = "name", target = "name")
    @Mapping(source = "balance", target = "balance")
    @Mapping(source = "currency", target = "currency")
    @Mapping(source = "status", target = "status")
    @Mapping(source = "openingDate", target = "openingDate")
    @Mapping(source = "createdAt", target = "createdAt")
    @Mapping(source = "updatedAt", target = "updatedAt")
    FinancialProduct toDomain(FinancialProductEntity entity);

    @Mapping(source = "clientUniqueCode", target = "clientUniqueCode")
    @Mapping(source = "uniqueProductNumber", target = "uniqueProductNumber")
    @Mapping(source = "typeProductId", target = "typeProductId")
    @Mapping(source = "name", target = "name")
    @Mapping(source = "balance", target = "balance")
    @Mapping(source = "currency", target = "currency")
    @Mapping(source = "status", target = "status")
    @Mapping(source = "openingDate", target = "openingDate")
    @Mapping(source = "createdAt", target = "createdAt")
    @Mapping(source = "updatedAt", target = "updatedAt")
    FinancialProductEntity toEntity(FinancialProduct product);
}
