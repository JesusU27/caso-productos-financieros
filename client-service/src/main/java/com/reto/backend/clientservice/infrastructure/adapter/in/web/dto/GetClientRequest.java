package com.reto.backend.clientservice.infrastructure.adapter.in.web.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class GetClientRequest {

    @NotBlank(message = "Encrypted code cannot be blank")
    @JsonProperty("encrypted_code")
    private String encryptedCode;
}
