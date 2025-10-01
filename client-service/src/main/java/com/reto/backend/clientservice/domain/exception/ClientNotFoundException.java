package com.reto.backend.clientservice.domain.exception;

/**
 * Domain exception: cliente no encontrado
 */
public class ClientNotFoundException extends RuntimeException {

    private final String uniqueCode;

    public ClientNotFoundException(String uniqueCode) {
        super("Client not found with unique code: " + uniqueCode);
        this.uniqueCode = uniqueCode;
    }

    public ClientNotFoundException(String uniqueCode, String message) {
        super(message);
        this.uniqueCode = uniqueCode;
    }

    public ClientNotFoundException(String uniqueCode, String message, Throwable cause) {
        super(message, cause);
        this.uniqueCode = uniqueCode;
    }

    public String getUniqueCode() {
        return uniqueCode;
    }
}
