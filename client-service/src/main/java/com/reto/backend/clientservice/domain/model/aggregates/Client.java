package com.reto.backend.clientservice.domain.model.aggregates;

import com.reto.backend.clientservice.domain.model.valueobjects.DocumentType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Client {

    private Long id;
    private String uniqueCode;
    private String firstName;
    private String lastName;
    private DocumentType documentType;
    private String documentNumber;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private boolean active; //SAFE DELETE

    public Client(String number, String fn, String ln, String dt, String dn, LocalDateTime ca, LocalDateTime ua, boolean b) {
        this.uniqueCode = number;
        this.firstName = fn;
        this.lastName = ln;
        this.documentType = DocumentType.valueOf(dt);
        this.documentNumber = dn;
        this.createdAt = ca;
        this.updatedAt = ua;
        this.active = b;

    }


    public String getFullName() {
        return firstName + " " + lastName;
    }


    //ver si el cliente esta activo
    public boolean isValidClient() {
        return active &&
                uniqueCode != null && !uniqueCode.trim().isEmpty() &&
                documentNumber != null && !documentNumber.trim().isEmpty();
    }
}
