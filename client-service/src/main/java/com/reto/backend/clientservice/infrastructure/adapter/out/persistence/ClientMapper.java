package com.reto.backend.clientservice.infrastructure.adapter.out.persistence;

import com.reto.backend.clientservice.domain.model.aggregates.Client;
import com.reto.backend.clientservice.infrastructure.adapter.out.persistence.entity.ClientEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

//mapper o assembler que convierte de datos de la bd a datos del backend o viceversa
@Mapper(componentModel = "spring")
public interface ClientMapper {

    @Mapping(source = "uniqueCode", target = "uniqueCode")
    @Mapping(source = "firstName", target = "firstName")
    @Mapping(source = "lastName", target = "lastName")
    @Mapping(source = "documentType", target = "documentType")
    @Mapping(source = "documentNumber", target = "documentNumber")
    @Mapping(source = "createdAt", target = "createdAt")
    @Mapping(source = "updatedAt", target = "updatedAt")
    @Mapping(source = "active", target = "active")
    Client toDomain(ClientEntity entity);

    @Mapping(source = "uniqueCode", target = "uniqueCode")
    @Mapping(source = "firstName", target = "firstName")
    @Mapping(source = "lastName", target = "lastName")
    @Mapping(source = "documentType", target = "documentType")
    @Mapping(source = "documentNumber", target = "documentNumber")
    @Mapping(source = "createdAt", target = "createdAt")
    @Mapping(source = "updatedAt", target = "updatedAt")
    @Mapping(source = "active", target = "active")
    ClientEntity toEntity(Client domain);
}
