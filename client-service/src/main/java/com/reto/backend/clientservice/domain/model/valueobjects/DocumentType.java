package com.reto.backend.clientservice.domain.model.valueobjects;

public enum DocumentType {
    CC("Citizenship Card"),
    CE("Foreigner ID"),
    PA("Passport"),
    TI("Identity Card");

    private final String description;

    DocumentType(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
