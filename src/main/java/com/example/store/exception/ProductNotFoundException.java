package com.example.store.exception;

import java.util.Collection;

public class ProductNotFoundException extends RuntimeException {
    public ProductNotFoundException(Collection<Long> ids) {
        super("Product(s) not found: " + ids);
    }
}
