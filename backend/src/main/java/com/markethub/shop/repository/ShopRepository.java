package com.markethub.shop.repository;

import com.markethub.shop.entity.Shop;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ShopRepository extends JpaRepository<Shop, Long> {
    boolean existsByNameIgnoreCase(String name);
    boolean existsBySlugIgnoreCase(String slug);
    List<Shop> findByOwnerEmailIgnoreCase(String email);
    Optional<Shop> findBySlugIgnoreCase(String slug);
}
