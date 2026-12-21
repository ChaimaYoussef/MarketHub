package com.markethub.shop.service;

import com.markethub.config.ResourceNotFoundException;
import com.markethub.shop.dto.ShopRequest;
import com.markethub.shop.dto.ShopResponse;
import com.markethub.shop.entity.Shop;
import com.markethub.shop.repository.ShopRepository;
import com.markethub.user.entity.User;
import com.markethub.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ShopService {

    private final ShopRepository shopRepository;
    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public List<ShopResponse> findAll() {
        return shopRepository.findAll().stream()
                .map(ShopResponse::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ShopResponse> findMyShops(String ownerEmail) {
        return shopRepository.findByOwnerEmailIgnoreCase(ownerEmail).stream()
                .map(ShopResponse::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public ShopResponse findById(Long id) {
        Shop shop = shopRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Shop not found with id: " + id));
        return ShopResponse.fromEntity(shop);
    }

    @Transactional
    public ShopResponse create(ShopRequest request, String ownerEmail) {
        User owner = userRepository.findByEmailIgnoreCase(ownerEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        String name = request.getName().trim();
        String slug = buildSlug(request.getSlug(), name);

        if (shopRepository.existsByNameIgnoreCase(name)) {
            throw new IllegalStateException("Shop name already exists: " + name);
        }
        if (shopRepository.existsBySlugIgnoreCase(slug)) {
            throw new IllegalStateException("Shop slug already exists: " + slug);
        }

        Shop shop = Shop.builder()
                .owner(owner)
                .name(name)
                .slug(slug)
                .description(request.getDescription())
                .logoUrl(request.getLogoUrl())
                .active(true)
                .build();

        return ShopResponse.fromEntity(shopRepository.save(shop));
    }

    @Transactional
    public ShopResponse update(Long id, ShopRequest request, String requesterEmail, boolean isAdmin) {
        Shop shop = shopRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Shop not found with id: " + id));

        if (!isAdmin && !shop.getOwner().getEmail().equalsIgnoreCase(requesterEmail)) {
            throw new AccessDeniedException("You can only update your own shop.");
        }

        String name = request.getName().trim();
        String slug = buildSlug(request.getSlug(), name);

        if (!shop.getName().equalsIgnoreCase(name) && shopRepository.existsByNameIgnoreCase(name)) {
            throw new IllegalStateException("Shop name already exists: " + name);
        }
        if (!shop.getSlug().equalsIgnoreCase(slug) && shopRepository.existsBySlugIgnoreCase(slug)) {
            throw new IllegalStateException("Shop slug already exists: " + slug);
        }

        shop.setName(name);
        shop.setSlug(slug);
        shop.setDescription(request.getDescription());
        shop.setLogoUrl(request.getLogoUrl());

        return ShopResponse.fromEntity(shopRepository.save(shop));
    }

    private String buildSlug(String customSlug, String fallbackName) {
        String source = (customSlug != null && !customSlug.isBlank()) ? customSlug : fallbackName;
        return source.trim().toLowerCase()
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("^-|-$", "");
    }
}
