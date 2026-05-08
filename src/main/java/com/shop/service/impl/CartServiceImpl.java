package com.shop.service.impl;

import com.shop.dto.request.CartItemRequest;
import com.shop.dto.response.CartResponse;
import com.shop.entity.Cart;
import com.shop.entity.CartItem;
import com.shop.entity.Product;
import com.shop.entity.User;
import com.shop.exception.BusinessException;
import com.shop.exception.ResourceNotFoundException;
import com.shop.repository.CartItemRepository;
import com.shop.repository.CartRepository;
import com.shop.repository.ProductRepository;
import com.shop.repository.UserRepository;
import com.shop.service.CartService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CartServiceImpl implements CartService {

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    @Override
    public CartResponse getCart(String email) {
        return CartResponse.from(getCartByEmail(email));
    }

    @Override
    @Transactional
    public CartResponse addItem(String email, CartItemRequest request) {
        Cart cart = getCartByEmail(email);
        Product product = productRepository.findById(request.getProductId())
                .filter(Product::getActive)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found"));

        if (product.getStockQuantity() < request.getQuantity()) {
            throw new BusinessException("Insufficient stock");
        }

        cartItemRepository.findByCartIdAndProductId(cart.getId(), product.getId())
                .ifPresentOrElse(
                        existing -> existing.setQuantity(existing.getQuantity() + request.getQuantity()),
                        () -> cart.getItems().add(CartItem.builder()
                                .cart(cart).product(product)
                                .quantity(request.getQuantity())
                                .unitPrice(product.getPrice())
                                .build())
                );

        return CartResponse.from(cartRepository.save(cart));
    }

    @Override
    @Transactional
    public CartResponse updateItem(String email, Long itemId, Integer quantity) {
        Cart cart = getCartByEmail(email);
        CartItem item = cart.getItems().stream()
                .filter(i -> i.getId().equals(itemId))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Cart item not found"));

        if (quantity <= 0) {
            cart.getItems().remove(item);
        } else {
            if (item.getProduct().getStockQuantity() < quantity) {
                throw new BusinessException("Insufficient stock");
            }
            item.setQuantity(quantity);
        }
        return CartResponse.from(cartRepository.save(cart));
    }

    @Override
    @Transactional
    public CartResponse removeItem(String email, Long itemId) {
        Cart cart = getCartByEmail(email);
        cart.getItems().removeIf(i -> i.getId().equals(itemId));
        return CartResponse.from(cartRepository.save(cart));
    }

    @Override
    @Transactional
    public void clearCart(String email) {
        Cart cart = getCartByEmail(email);
        cart.getItems().clear();
        cartRepository.save(cart);
    }

    private Cart getCartByEmail(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return cartRepository.findByUserId(user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Cart not found"));
    }
}
