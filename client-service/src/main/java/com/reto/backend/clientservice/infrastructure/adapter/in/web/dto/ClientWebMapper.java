package com.reto.backend.clientservice.infrastructure.adapter.in.web.dto;

import com.reto.backend.clientservice.domain.model.aggregates.Client;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ClientWebMapper {

    @Mapping(source = "uniqueCode", target = "uniqueCode")
    @Mapping(source = "firstName", target = "firstName")
    @Mapping(source = "lastName", target = "lastName")
    @Mapping(source = "documentType", target = "documentType")
    @Mapping(source = "documentNumber", target = "documentNumber")
    @Mapping(source = "createdAt", target = "createdAt")
    @Mapping(source = "updatedAt", target = "updatedAt")
    @Mapping(source = "active", target = "active")
    @Mapping(expression = "java(client.getFullName())", target = "fullName")
    ClientResponse toResponse(Client client);
}
