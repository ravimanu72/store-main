package com.example.store.service;

import com.example.store.dto.CreateOrderRequest;
import com.example.store.dto.OrderDTO;
import com.example.store.entity.Order;
import com.example.store.entity.Product;
import com.example.store.exception.OrderNotFoundException;
import com.example.store.exception.ProductNotFoundException;
import com.example.store.mapper.OrderMapper;
import com.example.store.repository.OrderRepository;
import com.example.store.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class OrderService {

    private final OrderRepository orderRepository;
    private final OrderMapper orderMapper;
    private final ProductRepository productRepository;

    public OrderService(OrderRepository orderRepository, OrderMapper orderMapper, ProductRepository productRepository) {
        this.orderRepository = orderRepository;
        this.orderMapper = orderMapper;
        this.productRepository = productRepository;
    }

    public OrderDTO findById(Long id) {
        return orderRepository.findById(id)
                .map(orderMapper::orderToOrderDTO)
                .orElseThrow(() -> new OrderNotFoundException(id));
    }

    @Transactional
    public OrderDTO create(CreateOrderRequest request) {
        List<Product> products = productRepository.findAllById(request.getProductIds());

        Set<Long> found = products.stream().map(Product::getId).collect(Collectors.toSet());
        List<Long> missing = request.getProductIds().stream()
                .filter(id -> !found.contains(id)).sorted().toList();
        if (!missing.isEmpty()) {
            throw new ProductNotFoundException(missing);
        }

        Order order = new Order();
        order.setDescription(request.getDescription());
        products.forEach(order::addProduct);
        return orderMapper.orderToOrderDTO(orderRepository.save(order));
    }
}
