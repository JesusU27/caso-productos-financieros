package com.reto.backend.bffservice.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@Data
@AllArgsConstructor
public class ClientWithProductsResponse {
    private ClientResponse client;
    private List<ProductResponse> products;
    private String trackingId;
}
