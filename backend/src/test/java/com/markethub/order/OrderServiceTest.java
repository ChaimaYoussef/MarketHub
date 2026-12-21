package com.markethub.order;

import com.markethub.cart.entity.Cart;
import com.markethub.cart.entity.CartItem;
import com.markethub.cart.repository.CartRepository;
import com.markethub.config.InsufficientStockException;
import com.markethub.order.dto.CancelOrderRequest;
import com.markethub.order.dto.CreateOrderRequest;
import com.markethub.order.dto.OrderResponse;
import com.markethub.order.entity.Order;
import com.markethub.order.entity.OrderItem;
import com.markethub.order.entity.OrderStatus;
import com.markethub.order.repository.OrderRepository;
import com.markethub.order.service.OrderService;
import com.markethub.product.entity.Product;
import com.markethub.product.repository.ProductRepository;
import com.markethub.shop.entity.Shop;
import com.markethub.shop.repository.ShopRepository;
import com.markethub.user.entity.User;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.access.AccessDeniedException;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;
    @Mock
    private CartRepository cartRepository;
    @Mock
    private ProductRepository productRepository;
    @Mock
    private ShopRepository shopRepository;

    @InjectMocks
    private OrderService orderService;

    private User buildUser(Long id, String email, String firstName) {
        return User.builder().id(id).firstName(firstName).lastName("User").email(email).build();
    }

    private Shop buildShop(Long id, User owner, String name) {
        return Shop.builder().id(id).owner(owner).name(name).slug(name.toLowerCase()).build();
    }

    private Product buildProduct(Long id, Shop shop, String title, String price, int stock) {
        return Product.builder()
                .id(id)
                .shop(shop)
                .title(title)
                .price(new BigDecimal(price))
                .stockQuantity(stock)
                .active(true)
                .build();
    }

    @Test
    void createOrderFromCart_snapshotsPricesLeavesStockUntouchedAndSetsPendingPayment() {
        User buyer = buildUser(1L, "buyer@markethub.com", "Alice");
        User seller = buildUser(2L, "seller@markethub.com", "Sam");
        Shop shop = buildShop(10L, seller, "VoltShop");
        Product product = buildProduct(5L, shop, "USB-C Dock", "59.90", 3);

        Cart cart = Cart.builder().id(100L).user(buyer).items(new ArrayList<>()).build();
        cart.getItems().add(CartItem.builder().id(1L).cart(cart).product(product).quantity(2).build());

        when(cartRepository.findByUserEmailIgnoreCase("buyer@markethub.com")).thenReturn(Optional.of(cart));
        when(productRepository.findByIdForUpdate(5L)).thenReturn(Optional.of(product));
        when(orderRepository.save(any(Order.class))).thenAnswer(inv -> {
            Order o = inv.getArgument(0);
            o.setId(50L);
            return o;
        });

        OrderResponse response = orderService.createOrderFromCart(
                "buyer@markethub.com",
                new CreateOrderRequest("123 Market St, Paris")
        );

        assertEquals(OrderStatus.PENDING_PAYMENT, response.getStatus());
        assertEquals(new BigDecimal("119.80"), response.getTotalAmount());
        assertEquals("USB-C Dock", response.getItems().get(0).getProductTitle());
        assertEquals(new BigDecimal("59.90"), response.getItems().get(0).getUnitPrice());
        // Stock must NOT be decremented before verified Stripe webhook confirmation
        assertEquals(3, product.getStockQuantity());
        verify(productRepository, never()).decrementStockIfAvailable(any(), anyInt());
        assertTrue(cart.getItems().isEmpty());
    }

    @Test
    void createOrderFromCart_rejectsInsufficientStock() {
        User buyer = buildUser(1L, "buyer@markethub.com", "Alice");
        User seller = buildUser(2L, "seller@markethub.com", "Sam");
        Shop shop = buildShop(10L, seller, "VoltShop");
        Product product = buildProduct(5L, shop, "Last Camera", "299.00", 1);

        Cart cart = Cart.builder().id(100L).user(buyer).items(new ArrayList<>()).build();
        cart.getItems().add(CartItem.builder().id(1L).cart(cart).product(product).quantity(2).build());

        when(cartRepository.findByUserEmailIgnoreCase("buyer@markethub.com")).thenReturn(Optional.of(cart));
        when(productRepository.findByIdForUpdate(5L)).thenReturn(Optional.of(product));

        assertThrows(
                InsufficientStockException.class,
                () -> orderService.createOrderFromCart("buyer@markethub.com", new CreateOrderRequest("Paris"))
        );
        verify(orderRepository, never()).save(any());
    }

    @Test
    void getOrderById_rejectsUnrelatedUser() {
        User buyer = buildUser(1L, "buyer@markethub.com", "Alice");
        User seller = buildUser(2L, "seller@markethub.com", "Sam");
        Shop shop = buildShop(10L, seller, "VoltShop");
        Product product = buildProduct(5L, shop, "Mouse", "25.00", 5);
        Order order = Order.builder().id(50L).buyer(buyer).items(new ArrayList<>()).build();
        order.getItems().add(OrderItem.builder().order(order).product(product).shop(shop).quantity(1).build());

        when(orderRepository.findById(50L)).thenReturn(Optional.of(order));

        assertThrows(
                AccessDeniedException.class,
                () -> orderService.getOrderById(50L, "stranger@markethub.com", false)
        );
    }

    @Test
    void getSellerOrders_rejectsAnotherSellersShop() {
        User owner = buildUser(2L, "owner@markethub.com", "Sam");
        Shop shop = buildShop(10L, owner, "OwnerShop");
        when(shopRepository.findById(10L)).thenReturn(Optional.of(shop));

        assertThrows(
                AccessDeniedException.class,
                () -> orderService.getSellerOrders("other@markethub.com", 10L, false, PageRequest.of(0, 10))
        );
    }

    @Test
    void cancelOrder_allowsPendingPaymentAndRejectsPaid() {
        User buyer = buildUser(1L, "buyer@markethub.com", "Alice");
        Order pending = Order.builder()
                .id(1L).buyer(buyer).status(OrderStatus.PENDING_PAYMENT)
                .totalAmount(BigDecimal.TEN).items(new ArrayList<>()).build();
        Order paid = Order.builder()
                .id(2L).buyer(buyer).status(OrderStatus.PAID)
                .totalAmount(BigDecimal.TEN).items(new ArrayList<>()).build();

        when(orderRepository.findById(1L)).thenReturn(Optional.of(pending));
        when(orderRepository.findById(2L)).thenReturn(Optional.of(paid));
        when(orderRepository.save(any(Order.class))).thenAnswer(inv -> inv.getArgument(0));

        OrderResponse cancelled = orderService.cancelOrder(
                1L, "buyer@markethub.com", false, new CancelOrderRequest("Changed mind")
        );
        assertEquals(OrderStatus.CANCELLED, cancelled.getStatus());

        assertThrows(
                IllegalStateException.class,
                () -> orderService.cancelOrder(2L, "buyer@markethub.com", false, null)
        );
    }

    @Test
    void confirmPaymentFromVerifiedWebhook_preventsOversellingUnderConcurrency() throws Exception {
        User buyer1 = buildUser(1L, "b1@markethub.com", "Buyer1");
        User buyer2 = buildUser(2L, "b2@markethub.com", "Buyer2");
        User seller = buildUser(3L, "seller@markethub.com", "Seller");
        Shop shop = buildShop(10L, seller, "VoltShop");
        Product lastItem = buildProduct(5L, shop, "Limited Item", "100.00", 1);

        Order order1 = Order.builder().id(101L).buyer(buyer1).status(OrderStatus.PENDING_PAYMENT)
                .totalAmount(new BigDecimal("100.00")).items(new ArrayList<>()).build();
        order1.getItems().add(OrderItem.builder()
                .id(1L).order(order1).product(lastItem).shop(shop)
                .productTitle("Limited Item").shopName("VoltShop")
                .quantity(1).unitPrice(new BigDecimal("100.00")).subtotal(new BigDecimal("100.00")).build());

        Order order2 = Order.builder().id(102L).buyer(buyer2).status(OrderStatus.PENDING_PAYMENT)
                .totalAmount(new BigDecimal("100.00")).items(new ArrayList<>()).build();
        order2.getItems().add(OrderItem.builder()
                .id(2L).order(order2).product(lastItem).shop(shop)
                .productTitle("Limited Item").shopName("VoltShop")
                .quantity(1).unitPrice(new BigDecimal("100.00")).subtotal(new BigDecimal("100.00")).build());

        // Atomic stock counter simulating PostgreSQL UPDATE ... WHERE stock_quantity >= qty
        AtomicInteger dbStock = new AtomicInteger(1);

        when(orderRepository.findById(101L)).thenReturn(Optional.of(order1));
        when(orderRepository.findById(102L)).thenReturn(Optional.of(order2));
        when(productRepository.findByIdForUpdate(5L)).thenReturn(Optional.of(lastItem));
        when(productRepository.decrementStockIfAvailable(eq(5L), eq(1))).thenAnswer(inv -> {
            int remaining = dbStock.get();
            if (remaining >= 1 && dbStock.compareAndSet(remaining, remaining - 1)) {
                return 1;
            }
            return 0;
        });
        when(orderRepository.save(any(Order.class))).thenAnswer(inv -> inv.getArgument(0));

        ExecutorService pool = Executors.newFixedThreadPool(2);
        CountDownLatch startGate = new CountDownLatch(1);
        List<Future<Boolean>> results = new ArrayList<>();

        for (Object[] call : new Object[][]{{101L, "pi_1"}, {102L, "pi_2"}}) {
            results.add(pool.submit(() -> {
                startGate.await();
                try {
                    orderService.confirmPaymentFromVerifiedWebhook((Long) call[0], (String) call[1]);
                    return true;
                } catch (InsufficientStockException ex) {
                    return false;
                }
            }));
        }

        startGate.countDown();
        long successes = 0;
        long failures = 0;
        for (Future<Boolean> f : results) {
            if (Boolean.TRUE.equals(f.get(5, TimeUnit.SECONDS))) {
                successes++;
            } else {
                failures++;
            }
        }
        pool.shutdown();

        assertEquals(1, successes);
        assertEquals(1, failures);
        assertEquals(0, dbStock.get());
    }
}
