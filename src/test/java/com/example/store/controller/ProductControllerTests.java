package com.example.store.controller;

import com.example.store.entity.Customer;
import com.example.store.entity.Order;
import com.example.store.entity.Product;
import com.example.store.mapper.ProductMapper;
import com.example.store.repository.ProductRepository;
import com.example.store.service.ProductService;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ProductController.class)
@ComponentScan(basePackageClasses = ProductMapper.class)
@Import(ProductService.class)
class ProductControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private ProductRepository productRepository;

    private Product product;

    @BeforeEach
    void setUp() {
        Customer customer = new Customer();
        customer.setId(1L);
        customer.setName("John Doe");

        product = new Product("Chair");
        product.setId(1L);

        Order first = new Order();
        first.setId(10L);
        first.setDescription("First order");
        first.setCustomer(customer);
        first.addProduct(product);

        Order second = new Order();
        second.setId(20L);
        second.setDescription("Second order");
        second.setCustomer(customer);
        second.addProduct(product);
    }

    @Test
    void testCreateProduct() throws Exception {
        Product saved = new Product("Chair");
        saved.setId(5L);
        when(productRepository.save(any(Product.class))).thenReturn(saved);

        mockMvc.perform(post("/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("description", "Chair"))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(5))
                .andExpect(jsonPath("$.description").value("Chair"))
                .andExpect(jsonPath("$.orderIds.length()").value(0));
    }

    @Test
    void testCreateProductWithBlankDescriptionReturnsBadRequest() throws Exception {
        mockMvc.perform(post("/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("description", " "))))
                .andExpect(status().isBadRequest());

        verify(productRepository, never()).save(any(Product.class));
    }

    @Test
    void testGetAllProductsIncludesOrderIds() throws Exception {
        when(productRepository.findAll()).thenReturn(List.of(product));

        mockMvc.perform(get("/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].description").value("Chair"))
                .andExpect(jsonPath("$[0].orderIds.length()").value(2))
                .andExpect(jsonPath("$[0].orderIds[0]").value(10))
                .andExpect(jsonPath("$[0].orderIds[1]").value(20));
    }

    @Test
    void testGetProductById() throws Exception {
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));

        mockMvc.perform(get("/products/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.description").value("Chair"))
                .andExpect(jsonPath("$.orderIds[0]").value(10))
                .andExpect(jsonPath("$.orderIds[1]").value(20));
    }

    @Test
    void testGetProductByIdNotFound() throws Exception {
        when(productRepository.findById(999L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/products/999")).andExpect(status().isNotFound());
    }
}
