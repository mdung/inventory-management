package com.inventory.masterdata.infrastructure.controller;

import com.inventory.masterdata.application.dto.CreateProductRequest;
import com.inventory.masterdata.application.dto.ProductResponse;
import com.inventory.masterdata.application.dto.ProductSearchRequest;
import com.inventory.masterdata.application.dto.UpdateProductRequest;
import com.inventory.masterdata.application.service.ProductManagementService;
import com.inventory.common.infrastructure.dto.ApiResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/v1/products")
@RequiredArgsConstructor
@Slf4j
public class ProductController {

    private final ProductManagementService productManagementService;

    @GetMapping
    @PreAuthorize("hasAuthority('PRODUCT_READ')")
    public ResponseEntity<ApiResponse<Page<ProductResponse>>> searchProducts(
            @ModelAttribute ProductSearchRequest searchRequest,
            Pageable pageable,
            HttpServletRequest request) {
        
        String tenantId = (String) request.getAttribute("tenantId");
        log.debug("Searching products with criteria: {} for tenant: {}", searchRequest, tenantId);
        
        Page<ProductResponse> products = productManagementService.searchProducts(searchRequest, pageable, tenantId);
        
        return ResponseEntity.ok(ApiResponse.success(products, "Products retrieved successfully"));
    }

    @GetMapping("/{productId}")
    @PreAuthorize("hasAuthority('PRODUCT_READ')")
    public ResponseEntity<ApiResponse<ProductResponse>> getProductById(
            @PathVariable UUID productId,
            HttpServletRequest request) {
        
        String tenantId = (String) request.getAttribute("tenantId");
        log.debug("Getting product by ID: {} for tenant: {}", productId, tenantId);
        
        ProductResponse product = productManagementService.getProductById(productId, tenantId);
        
        return ResponseEntity.ok(ApiResponse.success(product, "Product retrieved successfully"));
    }

    @GetMapping("/sku/{sku}")
    @PreAuthorize("hasAuthority('PRODUCT_READ')")
    public ResponseEntity<ApiResponse<ProductResponse>> getProductBySku(
            @PathVariable String sku,
            HttpServletRequest request) {
        
        String tenantId = (String) request.getAttribute("tenantId");
        log.debug("Getting product by SKU: {} for tenant: {}", sku, tenantId);
        
        ProductResponse product = productManagementService.getProductBySku(sku, tenantId);
        
        return ResponseEntity.ok(ApiResponse.success(product, "Product retrieved successfully"));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('PRODUCT_CREATE')")
    public ResponseEntity<ApiResponse<ProductResponse>> createProduct(
            @Valid @RequestBody CreateProductRequest request,
            HttpServletRequest httpRequest) {
        
        String tenantId = (String) httpRequest.getAttribute("tenantId");
        log.info("Creating new product with SKU: {} for tenant: {}", request.getSku(), tenantId);
        
        ProductResponse product = productManagementService.createProduct(request, tenantId);
        
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(product, "Product created successfully"));
    }

    @PutMapping("/{productId}")
    @PreAuthorize("hasAuthority('PRODUCT_UPDATE')")
    public ResponseEntity<ApiResponse<ProductResponse>> updateProduct(
            @PathVariable UUID productId,
            @Valid @RequestBody UpdateProductRequest request,
            HttpServletRequest httpRequest) {
        
        String tenantId = (String) httpRequest.getAttribute("tenantId");
        log.info("Updating product with ID: {} for tenant: {}", productId, tenantId);
        
        ProductResponse product = productManagementService.updateProduct(productId, request, tenantId);
        
        return ResponseEntity.ok(ApiResponse.success(product, "Product updated successfully"));
    }

    @DeleteMapping("/{productId}")
    @PreAuthorize("hasAuthority('PRODUCT_DELETE')")
    public ResponseEntity<ApiResponse<Void>> deleteProduct(
            @PathVariable UUID productId,
            HttpServletRequest request) {
        
        String tenantId = (String) request.getAttribute("tenantId");
        log.info("Deleting product with ID: {} for tenant: {}", productId, tenantId);
        
        productManagementService.deleteProduct(productId, tenantId);
        
        return ResponseEntity.ok(ApiResponse.success(null, "Product deleted successfully"));
    }

    @PatchMapping("/{productId}/status")
    @PreAuthorize("hasAuthority('PRODUCT_UPDATE')")
    public ResponseEntity<ApiResponse<Void>> updateProductStatus(
            @PathVariable UUID productId,
            @RequestParam String status,
            HttpServletRequest request) {
        
        String tenantId = (String) request.getAttribute("tenantId");
        log.info("Updating product status to: {} for product ID: {} and tenant: {}", status, productId, tenantId);
        
        productManagementService.updateProductStatus(productId, status, tenantId);
        
        return ResponseEntity.ok(ApiResponse.success(null, "Product status updated successfully"));
    }

    @GetMapping("/category/{categoryId}")
    @PreAuthorize("hasAuthority('PRODUCT_READ')")
    public ResponseEntity<ApiResponse<List<ProductResponse>>> getProductsByCategory(
            @PathVariable UUID categoryId,
            HttpServletRequest request) {
        
        String tenantId = (String) request.getAttribute("tenantId");
        log.debug("Getting products by category ID: {} for tenant: {}", categoryId, tenantId);
        
        List<ProductResponse> products = productManagementService.getProductsByCategory(categoryId, tenantId);
        
        return ResponseEntity.ok(ApiResponse.success(products, "Products retrieved successfully"));
    }

    @GetMapping("/brand/{brandId}")
    @PreAuthorize("hasAuthority('PRODUCT_READ')")
    public ResponseEntity<ApiResponse<List<ProductResponse>>> getProductsByBrand(
            @PathVariable UUID brandId,
            HttpServletRequest request) {
        
        String tenantId = (String) request.getAttribute("tenantId");
        log.debug("Getting products by brand ID: {} for tenant: {}", brandId, tenantId);
        
        List<ProductResponse> products = productManagementService.getProductsByBrand(brandId, tenantId);
        
        return ResponseEntity.ok(ApiResponse.success(products, "Products retrieved successfully"));
    }

    @GetMapping("/low-stock")
    @PreAuthorize("hasAuthority('PRODUCT_READ')")
    public ResponseEntity<ApiResponse<List<ProductResponse>>> getLowStockProducts(
            HttpServletRequest request) {
        
        String tenantId = (String) request.getAttribute("tenantId");
        log.debug("Getting low stock products for tenant: {}", tenantId);
        
        List<ProductResponse> products = productManagementService.getLowStockProducts(tenantId);
        
        return ResponseEntity.ok(ApiResponse.success(products, "Low stock products retrieved successfully"));
    }

    @GetMapping("/active")
    @PreAuthorize("hasAuthority('PRODUCT_READ')")
    public ResponseEntity<ApiResponse<List<ProductResponse>>> getActiveProducts(
            HttpServletRequest request) {
        
        String tenantId = (String) request.getAttribute("tenantId");
        log.debug("Getting active products for tenant: {}", tenantId);
        
        List<ProductResponse> products = productManagementService.getActiveProducts(tenantId);
        
        return ResponseEntity.ok(ApiResponse.success(products, "Active products retrieved successfully"));
    }
}
