package com.vendas.cadastro_service.exception;

public class CategoryInactiveException extends RuntimeException {
    public CategoryInactiveException(String message) {
        super(message);
    }
}
