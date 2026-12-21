package com.markethub.product;

import com.markethub.category.entity.Category;
import com.markethub.category.repository.CategoryRepository;
import com.markethub.product.dto.ProductRequest;
import com.markethub.product.dto.ProductResponse;
import com.markethub.product.entity.Product;
import com.markethub.product.repository.ProductRepository;
import com.markethub.product.service.ProductService;
import com.markethub.shop.entity.Shop;
import com.markethub.shop.repository.ShopRepository;
import com.markethub.user.entity.User;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.access.AccessDeniedException;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;
    @Mock
    private ShopRepository shopRepository;
    @Mock
    private CategoryRepository categoryRepository;

    @InjectMocks
    private ProductService productService;

    private Shop buildShop(String ownerEmail) {
        User owner = User.builder().id(1L).firstName("Sam").lastName("Seller").email(ownerEmail).build();
        return Shop.builder().id(10L).owner(owner).name("TechShop").slug("techshop").build();
    }

    private Category buildCategory() {
        return Category.builder().id(2L).name("Electronics").slug("electronics").build();
    }

    @Test
    void create_allowsShopOwner() {
        Shop shop = buildShop("owner@markethub.com");
        Category category = buildCategory();
        when(shopRepository.findById(10L)).thenReturn(Optional.of(shop));
        when(categoryRepository.findById(2L)).thenReturn(Optional.of(category));
        when(productRepository.existsBySlugIgnoreCase("wireless-mouse")).thenReturn(false);
        when(productRepository.save(any(Product.class))).thenAnswer(inv -> {
            Product p = inv.getArgument(0);
            p.setId(99L);
            return p;
        });

        ProductRequest request = ProductRequest.builder()
                .shopId(10L)
                .categoryId(2L)
                .title("Wireless Mouse")
                .price(new BigDecimal("29.99"))
                .stockQuantity(15)
                .build();

        ProductResponse response = productService.create(request, "owner@markethub.com", false);

        assertEquals(99L, response.getId());
        assertEquals("Wireless Mouse", response.getTitle());
        assertEquals("TechShop", response.getShopName());
    }

    @Test
    void create_rejectsNonOwnerSeller() {
        Shop shop = buildShop("owner@markethub.com");
        when(shopRepository.findById(10L)).thenReturn(Optional.of(shop));

        ProductRequest request = ProductRequest.builder()
                .shopId(10L)
                .categoryId(2L)
                .title("Unauthorized Item")
                .price(new BigDecimal("10.00"))
                .stockQuantity(5)
                .build();

        assertThrows(
                AccessDeniedException.class,
                () -> productService.create(request, "other@markethub.com", false)
        );
        verify(productRepository, never()).save(any());
    }

    @Test
    void delete_rejectsNonOwnerSeller() {
        Shop shop = buildShop("owner@markethub.com");
        Product product = Product.builder().id(5L).shop(shop).category(buildCategory()).title("Lamp").build();
        when(productRepository.findById(5L)).thenReturn(Optional.of(product));

        assertThrows(
                AccessDeniedException.class,
                () -> productService.delete(5L, "other@markethub.com", false)
        );
        verify(productRepository, never()).delete(any());
    }

    @Test
    void search_returnsPagedProducts() {
        Shop shop = buildShop("owner@markethub.com");
        Category category = buildCategory();
        Product product = Product.builder()
                .id(7L)
                .shop(shop)
                .category(category)
                .title("USB-C Hub")
                .price(new BigDecimal("39.99"))
                .stockQuantity(20)
                .active(true)
                .build();

        PageRequest pageable = PageRequest.of(0, 12);
        when(productRepository.search("usb", 2L, null, null, pageable))
                .thenReturn(new PageImpl<>(List.of(product), pageable, 1));

        Page<ProductResponse> result = productService.search("usb", 2L, null, null, pageable);

        assertEquals(1, result.getTotalElements());
        assertEquals("USB-C Hub", result.getContent().get(0).getTitle());
    }
}
