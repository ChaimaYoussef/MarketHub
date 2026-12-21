package com.markethub.cart.service;

import com.markethub.cart.dto.AddCartItemRequest;
import com.markethub.cart.dto.CartResponse;
import com.markethub.cart.dto.UpdateCartItemRequest;
import com.markethub.cart.entity.Cart;
import com.markethub.cart.entity.CartItem;
import com.markethub.cart.repository.CartItemRepository;
import com.markethub.cart.repository.CartRepository;
import com.markethub.config.InsufficientStockException;
import com.markethub.config.ResourceNotFoundException;
import com.markethub.product.entity.Product;
import com.markethub.product.repository.ProductRepository;
import com.markethub.user.entity.User;
import com.markethub.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CartService {

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    @Transactional
    public CartResponse getMyCart(String userEmail) {
        Cart cart = getOrCreateCart(userEmail);
        return CartResponse.fromEntity(cart);
    }

    @Transactional
    public CartResponse addItem(String userEmail, AddCartItemRequest request) {
        Cart cart = getOrCreateCart(userEmail);
        Product product = productRepository.findById(request.getProductId())
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + request.getProductId()));

        if (!product.isActive()) {
            throw new IllegalStateException("Product is no longer available: " + product.getTitle());
        }

        CartItem item = cart.getItems().stream()
                .filter(i -> i.getProduct().getId().equals(product.getId()))
                .findFirst()
                .orElse(null);

        int newQuantity = request.getQuantity() + (item != null ? item.getQuantity() : 0);
        validateStock(product, newQuantity);

        if (item == null) {
            item = CartItem.builder()
                    .cart(cart)
                    .product(product)
                    .quantity(newQuantity)
                    .build();
            cart.getItems().add(item);
        } else {
            item.setQuantity(newQuantity);
        }

        return CartResponse.fromEntity(cartRepository.save(cart));
    }

    @Transactional
    public CartResponse updateItemQuantity(String userEmail, Long itemId, UpdateCartItemRequest request) {
        CartItem item = cartItemRepository.findById(itemId)
                .orElseThrow(() -> new ResourceNotFoundException("Cart item not found with id: " + itemId));

        enforceCartOwnership(item, userEmail);

        Product product = item.getProduct();
        if (!product.isActive()) {
            throw new IllegalStateException("Product is no longer available: " + product.getTitle());
        }
        validateStock(product, request.getQuantity());

        item.setQuantity(request.getQuantity());
        cartItemRepository.save(item);

        return CartResponse.fromEntity(item.getCart());
    }

    @Transactional
    public CartResponse removeItem(String userEmail, Long itemId) {
        CartItem item = cartItemRepository.findById(itemId)
                .orElseThrow(() -> new ResourceNotFoundException("Cart item not found with id: " + itemId));

        enforceCartOwnership(item, userEmail);

        Cart cart = item.getCart();
        cart.getItems().remove(item);
        cartItemRepository.delete(item);

        return CartResponse.fromEntity(cartRepository.save(cart));
    }

    @Transactional
    public void clearCart(String userEmail) {
        Cart cart = getOrCreateCart(userEmail);
        cart.getItems().clear();
        cartRepository.save(cart);
    }

    @Transactional
    public Cart getOrCreateCart(String userEmail) {
        return cartRepository.findByUserEmailIgnoreCase(userEmail)
                .orElseGet(() -> {
                    User user = userRepository.findByEmailIgnoreCase(userEmail)
                            .orElseThrow(() -> new ResourceNotFoundException("Authenticated user not found"));
                    Cart newCart = Cart.builder().user(user).build();
                    return cartRepository.save(newCart);
                });
    }

    private void enforceCartOwnership(CartItem item, String userEmail) {
        if (!item.getCart().getUser().getEmail().equalsIgnoreCase(userEmail)) {
            throw new AccessDeniedException("You can only modify your own shopping cart.");
        }
    }

    private void validateStock(Product product, int requestedQuantity) {
        if (requestedQuantity <= 0) {
            throw new IllegalArgumentException("Quantity must be at least 1.");
        }
        if (product.getStockQuantity() < requestedQuantity) {
            throw new InsufficientStockException(
                    "Insufficient stock for '" + product.getTitle() + "'. Available: " + product.getStockQuantity()
            );
        }
    }
}
