package com.reto.backend.bffservice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ClientResponse {
    private Long id;
    private boolean active;
    private String unique_code;
    private String first_name;
    private String last_name;
    private String document_type;
    private String document_number;
    private String full_name;
    private LocalDateTime created_at;
    private LocalDateTime updated_at;
}
