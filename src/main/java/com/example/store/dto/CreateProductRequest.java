package com.example.store.dto;

import jakarta.validation.constraints.NotBlank;

import lombok.Data;

@Data
public class CreateProductRequest {
    @NotBlank(message = "Description must not be blank")
    private String description;
}
