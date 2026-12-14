package com.example.store.service;

import com.example.store.dto.CreateOrderRequest;
import com.example.store.dto.OrderDTO;
import com.example.store.entity.Customer;
import com.example.store.entity.Order;
import com.example.store.entity.Product;
import com.example.store.exception.CustomerNotFoundException;
import com.example.store.exception.OrderNotFoundException;
import com.example.store.exception.ProductNotFoundException;
import com.example.store.mapper.OrderMapper;
import com.example.store.repository.CustomerRepository;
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
    private final CustomerRepository customerRepository;
    private final ProductRepository productRepository;

    public OrderService(
            OrderRepository orderRepository,
            OrderMapper orderMapper,
            CustomerRepository customerRepository,
            ProductRepository productRepository) {
        this.orderRepository = orderRepository;
        this.orderMapper = orderMapper;
        this.customerRepository = customerRepository;
        this.productRepository = productRepository;
    }

    public List<OrderDTO> findAll() {
        return orderMapper.ordersToOrderDTOs(orderRepository.findAll());
    }

    public OrderDTO findById(Long id) {
        return orderRepository
                .findById(id)
                .map(orderMapper::orderToOrderDTO)
                .orElseThrow(() -> new OrderNotFoundException(id));
    }

    @Transactional
    public OrderDTO create(CreateOrderRequest request) {
        Customer customer = customerRepository
                .findById(request.getCustomerId())
                .orElseThrow(() -> new CustomerNotFoundException(request.getCustomerId()));

        List<Product> products = loadProducts(request.getProductIds());

        Order order = new Order();
        order.setDescription(request.getDescription());
        order.setCustomer(customer);
        products.forEach(order::addProduct);

        return orderMapper.orderToOrderDTO(orderRepository.save(order));
    }

    private List<Product> loadProducts(Set<Long> productIds) {
        List<Product> products = productRepository.findAllById(productIds);

        Set<Long> found = products.stream().map(Product::getId).collect(Collectors.toSet());
        List<Long> missing =
                productIds.stream().filter(id -> !found.contains(id)).sorted().toList();

        if (!missing.isEmpty()) {
            throw new ProductNotFoundException(missing);
        }
        return products;
    }
}
