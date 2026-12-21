package com.markethub.product.service;

import com.markethub.category.entity.Category;
import com.markethub.category.repository.CategoryRepository;
import com.markethub.config.ResourceNotFoundException;
import com.markethub.product.dto.ProductRequest;
import com.markethub.product.dto.ProductResponse;
import com.markethub.product.entity.Product;
import com.markethub.product.repository.ProductRepository;
import com.markethub.shop.entity.Shop;
import com.markethub.shop.repository.ShopRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;
    private final ShopRepository shopRepository;
    private final CategoryRepository categoryRepository;

    @Transactional(readOnly = true)
    public Page<ProductResponse> listActive(Pageable pageable) {
        return productRepository.findByActiveTrue(pageable).map(ProductResponse::fromEntity);
    }

    @Transactional(readOnly = true)
    public Page<ProductResponse> listByShop(Long shopId, Pageable pageable) {
        return productRepository.findByShopIdAndActiveTrue(shopId, pageable).map(ProductResponse::fromEntity);
    }

    @Transactional(readOnly = true)
    public Page<ProductResponse> search(
            String keyword,
            Long categoryId,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            Pageable pageable
    ) {
        String normalizedKeyword = (keyword != null && !keyword.isBlank()) ? keyword.trim() : null;
        return productRepository.search(normalizedKeyword, categoryId, minPrice, maxPrice, pageable)
                .map(ProductResponse::fromEntity);
    }

    @Transactional(readOnly = true)
    public ProductResponse findById(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));
        return ProductResponse.fromEntity(product);
    }

    @Transactional
    public ProductResponse create(ProductRequest request, String sellerEmail, boolean isAdmin) {
        Shop shop = shopRepository.findById(request.getShopId())
                .orElseThrow(() -> new ResourceNotFoundException("Shop not found with id: " + request.getShopId()));
        enforceOwnership(shop, sellerEmail, isAdmin);

        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + request.getCategoryId()));

        String slug = buildUniqueSlug(request.getSlug(), request.getTitle());

        Product product = Product.builder()
                .shop(shop)
                .category(category)
                .title(request.getTitle().trim())
                .slug(slug)
                .description(request.getDescription())
                .price(request.getPrice())
                .stockQuantity(request.getStockQuantity())
                .imageUrl(request.getImageUrl())
                .active(request.getActive() == null || request.getActive())
                .build();

        return ProductResponse.fromEntity(productRepository.save(product));
    }

    @Transactional
    public ProductResponse update(Long id, ProductRequest request, String sellerEmail, boolean isAdmin) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));
        enforceOwnership(product.getShop(), sellerEmail, isAdmin);

        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + request.getCategoryId()));

        product.setCategory(category);
        product.setTitle(request.getTitle().trim());
        product.setDescription(request.getDescription());
        product.setPrice(request.getPrice());
        product.setStockQuantity(request.getStockQuantity());
        product.setImageUrl(request.getImageUrl());
        if (request.getActive() != null) {
            product.setActive(request.getActive());
        }

        return ProductResponse.fromEntity(productRepository.save(product));
    }

    @Transactional
    public void delete(Long id, String sellerEmail, boolean isAdmin) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));
        enforceOwnership(product.getShop(), sellerEmail, isAdmin);
        productRepository.delete(product);
    }

    private void enforceOwnership(Shop shop, String requesterEmail, boolean isAdmin) {
        if (!isAdmin && !shop.getOwner().getEmail().equalsIgnoreCase(requesterEmail)) {
            throw new AccessDeniedException("You can only manage products in your own shop.");
        }
    }

    private String buildUniqueSlug(String customSlug, String title) {
        String source = (customSlug != null && !customSlug.isBlank()) ? customSlug : title;
        String base = source.trim().toLowerCase()
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("^-|-$", "");
        if (!productRepository.existsBySlugIgnoreCase(base)) {
            return base;
        }
        return base + "-" + UUID.randomUUID().toString().substring(0, 6);
    }
}
