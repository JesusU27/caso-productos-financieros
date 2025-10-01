package com.reto.backend.financialproductsservice.domain.exception;

public class FinancialProductNotFoundException extends RuntimeException {
    public FinancialProductNotFoundException(String msg) { super(msg); }
}

