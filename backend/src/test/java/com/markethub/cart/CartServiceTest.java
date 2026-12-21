package com.markethub.cart;

import com.markethub.cart.dto.AddCartItemRequest;
import com.markethub.cart.dto.CartResponse;
import com.markethub.cart.dto.UpdateCartItemRequest;
import com.markethub.cart.entity.Cart;
import com.markethub.cart.entity.CartItem;
import com.markethub.cart.repository.CartItemRepository;
import com.markethub.cart.repository.CartRepository;
import com.markethub.cart.service.CartService;
import com.markethub.config.InsufficientStockException;
import com.markethub.product.entity.Product;
import com.markethub.product.repository.ProductRepository;
import com.markethub.shop.entity.Shop;
import com.markethub.user.entity.User;
import com.markethub.user.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CartServiceTest {

    @Mock
    private CartRepository cartRepository;
    @Mock
    private CartItemRepository cartItemRepository;
    @Mock
    private ProductRepository productRepository;
    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private CartService cartService;

    private User buildUser(Long id, String email) {
        return User.builder().id(id).firstName("Alice").lastName("Buyer").email(email).build();
    }

    private Product buildProduct(Long id, String price, int stock) {
        Shop shop = Shop.builder().id(10L).name("VoltShop").slug("voltshop").build();
        return Product.builder()
                .id(id)
                .shop(shop)
                .title("Keyboard")
                .price(new BigDecimal(price))
                .stockQuantity(stock)
                .active(true)
                .build();
    }

    @Test
    void addItem_calculatesSubtotalsAndTotal() {
        User user = buildUser(1L, "alice@markethub.com");
        Cart cart = Cart.builder().id(100L).user(user).items(new ArrayList<>()).build();
        Product product = buildProduct(5L, "49.50", 10);

        when(cartRepository.findByUserEmailIgnoreCase("alice@markethub.com")).thenReturn(Optional.of(cart));
        when(productRepository.findById(5L)).thenReturn(Optional.of(product));
        when(cartRepository.save(any(Cart.class))).thenAnswer(inv -> inv.getArgument(0));

        CartResponse response = cartService.addItem("alice@markethub.com", new AddCartItemRequest(5L, 2));

        assertEquals(2, response.getTotalItems());
        assertEquals(new BigDecimal("99.00"), response.getTotalAmount());
        assertEquals(new BigDecimal("99.00"), response.getItems().get(0).getSubtotal());
    }

    @Test
    void addItem_rejectsInsufficientStock() {
        User user = buildUser(1L, "alice@markethub.com");
        Cart cart = Cart.builder().id(100L).user(user).items(new ArrayList<>()).build();
        Product product = buildProduct(5L, "49.50", 1);

        when(cartRepository.findByUserEmailIgnoreCase("alice@markethub.com")).thenReturn(Optional.of(cart));
        when(productRepository.findById(5L)).thenReturn(Optional.of(product));

        assertThrows(
                InsufficientStockException.class,
                () -> cartService.addItem("alice@markethub.com", new AddCartItemRequest(5L, 2))
        );
        verify(cartRepository, never()).save(any());
    }

    @Test
    void removeItem_removesItemFromUsersCart() {
        User user = buildUser(1L, "alice@markethub.com");
        Cart cart = Cart.builder().id(100L).user(user).items(new ArrayList<>()).build();
        Product product = buildProduct(5L, "20.00", 5);
        CartItem item = CartItem.builder().id(77L).cart(cart).product(product).quantity(1).build();
        cart.getItems().add(item);

        when(cartItemRepository.findById(77L)).thenReturn(Optional.of(item));
        when(cartRepository.save(any(Cart.class))).thenAnswer(inv -> inv.getArgument(0));

        CartResponse response = cartService.removeItem("alice@markethub.com", 77L);

        assertEquals(0, response.getTotalItems());
        assertEquals(new BigDecimal("0.00"), response.getTotalAmount());
        verify(cartItemRepository).delete(item);
    }

    @Test
    void updateItem_rejectsOtherUsersCart() {
        User owner = buildUser(1L, "owner@markethub.com");
        Cart cart = Cart.builder().id(100L).user(owner).items(new ArrayList<>()).build();
        Product product = buildProduct(5L, "20.00", 5);
        CartItem item = CartItem.builder().id(77L).cart(cart).product(product).quantity(1).build();

        when(cartItemRepository.findById(77L)).thenReturn(Optional.of(item));

        assertThrows(
                AccessDeniedException.class,
                () -> cartService.updateItemQuantity("intruder@markethub.com", 77L, new UpdateCartItemRequest(2))
        );
        verify(cartItemRepository, never()).save(any());
    }
}
