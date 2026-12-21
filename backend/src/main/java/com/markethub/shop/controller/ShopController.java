package com.markethub.shop.controller;

import com.markethub.config.ApiResponse;
import com.markethub.shop.dto.ShopRequest;
import com.markethub.shop.dto.ShopResponse;
import com.markethub.shop.service.ShopService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/shops")
@RequiredArgsConstructor
public class ShopController {

    private final ShopService shopService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<ShopResponse>>> listAll() {
        return ResponseEntity.ok(ApiResponse.ok(shopService.findAll()));
    }

    @GetMapping("/my")
    @PreAuthorize("hasAnyRole('SELLER', 'ADMIN')")
    public ResponseEntity<ApiResponse<List<ShopResponse>>> listMine(Authentication authentication) {
        return ResponseEntity.ok(ApiResponse.ok(shopService.findMyShops(authentication.getName())));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ShopResponse>> getById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(shopService.findById(id)));
    }

    @PostMapping
    @PreAuthorize("hasRole('SELLER')")
    public ResponseEntity<ApiResponse<ShopResponse>> create(
            @Valid @RequestBody ShopRequest request,
            Authentication authentication
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Shop created", shopService.create(request, authentication.getName())));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('SELLER', 'ADMIN')")
    public ResponseEntity<ApiResponse<ShopResponse>> update(
            @PathVariable Long id,
            @Valid @RequestBody ShopRequest request,
            Authentication authentication
    ) {
        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        return ResponseEntity.ok(
                ApiResponse.ok("Shop updated", shopService.update(id, request, authentication.getName(), isAdmin))
        );
    }
}
