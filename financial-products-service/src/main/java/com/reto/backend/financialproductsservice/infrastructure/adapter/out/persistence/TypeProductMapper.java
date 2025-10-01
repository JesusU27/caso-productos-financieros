package com.reto.backend.financialproductsservice.infrastructure.adapter.out.persistence;




import com.reto.backend.financialproductsservice.domain.model.entities.TypeProduct;
import com.reto.backend.financialproductsservice.infrastructure.adapter.out.persistence.entity.TypeProductEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface TypeProductMapper {

    @Mapping(source = "id", target = "id")
    @Mapping(source = "uniqueCode", target = "uniqueCode")
    @Mapping(source = "name", target = "name")
    @Mapping(source = "description", target = "description")
    @Mapping(source = "active", target = "active")
    @Mapping(source = "createdAt", target = "createdAt")
    @Mapping(source = "updatedAt", target = "updatedAt")
    TypeProduct toDomain(TypeProductEntity entity);

    @Mapping(source = "id", target = "id")
    @Mapping(source = "uniqueCode", target = "uniqueCode")
    @Mapping(source = "name", target = "name")
    @Mapping(source = "description", target = "description")
    @Mapping(source = "active", target = "active")
    @Mapping(source = "createdAt", target = "createdAt")
    @Mapping(source = "updatedAt", target = "updatedAt")
    TypeProductEntity toEntity(TypeProduct domain);
}

