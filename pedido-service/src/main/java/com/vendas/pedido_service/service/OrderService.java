package com.vendas.pedido_service.service;

import com.vendas.pedido_service.dto.OrderResponseDto;
import com.vendas.pedido_service.event.OrderEventPublisher;
import com.vendas.pedido_service.exception.*;
import com.vendas.pedido_service.integration.AddressClient;
import com.vendas.pedido_service.integration.ProductClient;
import com.vendas.pedido_service.integration.dto.AddressResponse;
import com.vendas.pedido_service.integration.dto.ProductResponse;
import com.vendas.pedido_service.mapper.OrderMapper;
import com.vendas.pedido_service.model.*;
import com.vendas.pedido_service.repository.CartRepository;
import com.vendas.pedido_service.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.client.RestClientException;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderService {

    private final CartRepository cartRepository;
    private final OrderRepository orderRepository;
    private final OrderMapper orderMapper;
    private final ProductClient productClient;
    private final AddressClient addressClient;
    private final TransactionTemplate transactionTemplate;
    private final OrderEventPublisher orderEventPublisher;




    public OrderResponseDto createFromCart(UUID userId, String accessToken){
        Cart cart = cartRepository.findByUserId(userId)
                .orElseThrow(() -> new AddressRequiredException("Cart not found for user."));

        if (cart.getItems().isEmpty()){
            throw new EmptyCartException("Cannot create order from an empty cart.");
        }

        Order order = new Order();
        order.setUserId(userId);
        order.setShippingAddress(loadShippingAddress(accessToken));

        BigDecimal total = BigDecimal.ZERO;
        for (CartItem cartItem : cart.getItems()){
            ProductResponse product = findProduct(cartItem.getProductId());

            OrderItem item = new OrderItem();
            item.setOrder(order);
            item.setProductId(cartItem.getProductId());
            item.setProductName(product.name());
            item.setUnitPrice(product.unitPrice());
            item.setQuantity(cartItem.getQuantity());
            order.getItems().add(item);

            total = total.add(product.unitPrice().multiply(BigDecimal.valueOf(cartItem.getQuantity())));
        }
        order.setTotal(total);

        Order saved = transactionTemplate.execute(status -> {
            Order persisted = orderRepository.save(order);
            cartRepository.findByUserId(userId)
                    .ifPresent(current -> current.getItems().clear());
            return persisted;
        });
        orderEventPublisher.publishOrderCreated(saved);

        return orderMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<OrderResponseDto> findAll(UUID userId){
        return orderMapper.toResponseList(
                orderRepository.findByUserIdOrderByCreatedAtDesc(userId));
    }

    @Transactional(readOnly = true)
    public OrderResponseDto findById(UUID userId, UUID orderId){
        Order order = orderRepository.findByIdAndUserId(orderId, userId)
                .orElseThrow(() -> new OrderNotFoundException("Order not found for user."));
        return orderMapper.toResponse(order);
    }



    private ShippingAddress loadShippingAddress(String accessToken){
        AddressResponse address;
        try {
            address = addressClient.findMyAddress(accessToken)
                    .orElseThrow(() -> new AddressRequiredException("Delivery address is required. Complete your registration before ordering."));
        }catch (RestClientException ex){
            log.error("Address lookup failed", ex);
            throw new UserServiceUnavailableException("User service is unavailable. Try again later.");
        }

        ShippingAddress shipping = new ShippingAddress();
        shipping.setStreet(address.street());
        shipping.setNumber(address.number());
        shipping.setComplement(address.complement());
        shipping.setNeighborhood(address.neighborhood());
        shipping.setCity(address.city());
        shipping.setState(address.state());
        shipping.setZipCode(address.zipCode());
        return shipping;
    }

    private ProductResponse findProduct(UUID productId){
        try {
            return productClient.findById(productId)
                    .orElseThrow(() -> new ProductServiceUnavailableException("Product service is unavailable. Try again later."));
        }catch (RestClientException ex){
            log.error("Product lookup failed for Product", ex);
            throw new ProductServiceUnavailableException("Product service is unavailable. Try again later.");
        }
    }
}
