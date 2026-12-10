package com.example.store.service;

import com.example.store.dto.CustomerDTO;
import com.example.store.entity.Customer;
import com.example.store.mapper.CustomerMapper;
import com.example.store.repository.CustomerRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class CustomerService {

    private final CustomerRepository customerRepository;
    private final CustomerMapper customerMapper;

    public CustomerService(CustomerRepository customerRepository, CustomerMapper customerMapper) {
        this.customerRepository = customerRepository;
        this.customerMapper = customerMapper;
    }

    public List<CustomerDTO> find(String name) {
        List<Customer> customers;

        if (name == null || name.isBlank()) {
            customers = customerRepository.findAll();
        } else {
            String term = name.trim();
            // A substring of a single word can't contain whitespace,
            // so a multi-word term can never match.
            customers = term.matches(".*\\s.*")
                    ? List.of()
                    : customerRepository.findByNameContainingIgnoreCase(term);
        }
        return customerMapper.customersToCustomerDTOs(customers);
    }
}
