package com.example.store.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.Set;

@Data
public class CreateOrderRequest {
    @NotBlank(message = "Description must not be blank")
    private String description;

    @NotNull
    private Long customerId; // the order table has customer_id NOT NULL

    @NotEmpty
    private Set<Long> productIds; // an order needs at least one product
}
