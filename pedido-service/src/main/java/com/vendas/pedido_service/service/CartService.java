package com.vendas.pedido_service.service;


import com.vendas.pedido_service.dto.CartItemRequestDto;
import com.vendas.pedido_service.dto.CartResponseDto;
import com.vendas.pedido_service.exception.CartItemNotFoundException;
import com.vendas.pedido_service.exception.ProductNotFoundException;
import com.vendas.pedido_service.exception.ProductServiceUnavailableException;
import com.vendas.pedido_service.integration.ProductClient;
import com.vendas.pedido_service.integration.dto.ProductResponse;
import com.vendas.pedido_service.mapper.CartMapper;
import com.vendas.pedido_service.model.Cart;
import com.vendas.pedido_service.model.CartItem;
import com.vendas.pedido_service.repository.CartRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClientException;

import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class CartService {

    private static final int MAX_QUANTITY = 99;

    private final CartRepository cartRepository;
    private final CartMapper cartMapper;
    private final ProductClient productClient;

    @Transactional(readOnly = true)
    public CartResponseDto getCart(UUID userId){
        Cart cart = cartRepository.findByUserId(userId)
                .orElseGet(() -> emptyCart(userId));
        return cartMapper.toResponse(cart);
    }

    public CartResponseDto addItem(UUID userId, CartItemRequestDto dto){
        ProductResponse product = findProduct(dto.productId());

        Cart cart = cartRepository.findByUserId(userId)
                .orElseGet(() -> emptyCart(userId));

        CartItem item = cart.getItems().stream()
                .filter(i -> i.getProductId().equals(dto.productId()))
                .findFirst()
                .orElseGet(() -> {
                    CartItem created = new CartItem();
                    created.setCart(cart);
                    created.setProductId(dto.productId());
                    created.setQuantity(0);
                    cart.getItems().add(created);
                    return created;
                });
        item.setProductName(product.name());
        item.setUnitPrice(product.unitPrice());
        item.setQuantity(Math.min(MAX_QUANTITY, item.getQuantity() + dto.quantity()));

        return cartMapper.toResponse(cartRepository.save(cart));

    }

    public CartResponseDto removeItem(UUID userId, UUID productId){
        Cart cart = cartRepository.findByUserId(userId)
                .orElseThrow(() -> new CartItemNotFoundException("Cart item not found for user: " + userId + " and product: " + productId));
        boolean removed = cart.getItems()
                .removeIf(item -> item.getProductId().equals(productId));

        if (!removed){
            throw new CartItemNotFoundException("Cart item not found for user: " + userId + " and product: " + productId);
        }

        return cartMapper.toResponse(cartRepository.save(cart));
    }


    private ProductResponse findProduct(UUID productId){
        try {
            return productClient.findById(productId)
                    .orElseThrow(() -> new ProductNotFoundException("Product not found."));
        }catch (RestClientException ex){
            log.error("Product lookup failed for product ID: {}", productId, ex);
            throw new ProductServiceUnavailableException("Product service is unavailable. Please try again later.");
        }
    }

    private Cart emptyCart(UUID userId){
        Cart cart = new Cart();
        cart.setUserId(userId);
        return cart;
    }
}
