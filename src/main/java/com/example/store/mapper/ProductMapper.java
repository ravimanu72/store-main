package com.example.store.mapper;

import com.example.store.dto.CreateProductRequest;
import com.example.store.dto.ProductDTO;
import com.example.store.entity.Order;
import com.example.store.entity.Product;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import java.util.List;
import java.util.Set;

@Mapper(componentModel = "spring")
public interface ProductMapper {

    @Mapping(target = "orderIds", source = "orders", qualifiedByName = "ordersToIds")
    ProductDTO toDto(Product product);

    List<ProductDTO> toDtos(List<Product> products);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "orders", ignore = true)
    Product toEntity(CreateProductRequest request);

    @Named("ordersToIds")
    default List<Long> ordersToIds(Set<Order> orders) {
        if (orders == null) {
            return List.of();
        }
        return orders.stream().map(Order::getId).sorted().toList();
    }
}
