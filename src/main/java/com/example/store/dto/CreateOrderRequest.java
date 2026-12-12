package com.example.store.dto;

import lombok.Data;

import java.util.Set;

@Data
public class CreateOrderRequest {
    //@NotBlank
    private String description;

    //@NotNull
    private Long customerId;        // the order table has customer_id NOT NULL

    //@NotEmpty
    private Set<Long> productIds;   // an order needs at least one product
}