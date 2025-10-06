package com.inventory.masterdata.application.service;

import com.inventory.common.domain.exception.BusinessException;
import com.inventory.common.domain.exception.ResourceNotFoundException;
import com.inventory.masterdata.domain.entity.Product;
import com.inventory.masterdata.domain.entity.ProductBrand;
import com.inventory.masterdata.domain.entity.ProductCategory;
import com.inventory.masterdata.domain.repository.ProductRepository;
import com.inventory.masterdata.domain.repository.ProductBrandRepository;
import com.inventory.masterdata.domain.repository.ProductCategoryRepository;
import com.inventory.masterdata.application.dto.CreateProductRequest;
import com.inventory.masterdata.application.dto.UpdateProductRequest;
import com.inventory.masterdata.application.dto.ProductResponse;
import com.inventory.masterdata.application.dto.ProductSearchRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProductManagementService {

    private final ProductRepository productRepository;
    private final ProductBrandRepository productBrandRepository;
    private final ProductCategoryRepository productCategoryRepository;

    @Transactional(readOnly = true)
    public Page<ProductResponse> searchProducts(ProductSearchRequest req, Pageable pageable, String tenantId) {
        log.debug("Searching products with criteria: {} for tenant: {}", req, tenantId);

        final Boolean activeOnly =
                (req.getStatus() != null && "ACTIVE".equalsIgnoreCase(req.getStatus()))
                        ? Boolean.TRUE : null;

        Page<Product> products = productRepository.findBySearchCriteria(
                likeOrNull(req.getName()),
                likeOrNull(req.getSku()),

                // category: pass same value to the pair
                req.getCategoryId(),  // categoryIdNull (used in IS NULL)
                req.getCategoryId(),  // categoryIdEq   (used in =)

                // brand: pass same value to the pair
                req.getBrandId(),     // brandIdNull
                req.getBrandId(),     // brandIdEq

                req.getStatus(),
                activeOnly,
                tenantId,
                pageable
        );

        return products.map(this::mapToProductResponse);
    }




    @Transactional(readOnly = true)
    @Cacheable(value = "product-cache", key = "#tenantId + ':' + #productId", unless = "#result == null")
    public ProductResponse getProductById(UUID productId, String tenantId) {
        log.debug("Getting product by ID: {} for tenant: {}", productId, tenantId);
        
        Product product = productRepository.findByIdAndTenantId(productId, tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with ID: " + productId));
        
        return mapToProductResponse(product);
    }

    @Transactional(readOnly = true)
    @Cacheable(value = "product-cache", key = "#tenantId + ':sku:' + #sku", unless = "#result == null")
    public ProductResponse getProductBySku(String sku, String tenantId) {
        log.debug("Getting product by SKU: {} for tenant: {}", sku, tenantId);
        
        Product product = productRepository.findBySkuAndTenantId(sku, tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with SKU: " + sku));
        
        return mapToProductResponse(product);
    }

    @Transactional(readOnly = true)
    @Cacheable(value = "product-cache", key = "#tenantId + ':active'", unless = "#result.isEmpty()")
    public List<ProductResponse> getActiveProducts(String tenantId) {
        log.debug("Getting active products for tenant: {}", tenantId);
        
        List<Product> products = productRepository.findByIsActiveTrueAndTenantId(tenantId);
        return products.stream()
                .map(this::mapToProductResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    @CacheEvict(value = {"product-cache", "inventory-cache"}, allEntries = true)
    public ProductResponse createProduct(CreateProductRequest request, String tenantId) {
        log.info("Creating new product with SKU: {} for tenant: {}", request.getSku(), tenantId);
        
        validateCreateProductRequest(request);
        
        // Check if SKU already exists
        if (productRepository.existsBySkuAndTenantId(request.getSku(), tenantId)) {
            throw new BusinessException("Product with SKU '" + request.getSku() + "' already exists");
        }
        
        // Validate brand and category exist
        ProductBrand brand = null;
        if (request.getBrandId() != null) {
            brand = productBrandRepository.findByIdAndTenantId(request.getBrandId(), tenantId)
                    .orElseThrow(() -> new ResourceNotFoundException("Brand not found with ID: " + request.getBrandId()));
        }
        
        ProductCategory category = null;
        if (request.getCategoryId() != null) {
            category = productCategoryRepository.findByIdAndTenantId(request.getCategoryId(), tenantId)
                    .orElseThrow(() -> new ResourceNotFoundException("Category not found with ID: " + request.getCategoryId()));
        }
        
        Product product = Product.builder()
                .sku(request.getSku())
                .name(request.getName())
                .description(request.getDescription())
                .brand(brand)
                .category(category)
                .unitOfMeasure(request.getUnitOfMeasure())
                .costingMethod(request.getCostingMethod())
                .standardCost(request.getStandardCost())
                .sellingPrice(request.getListPrice())
                .minStockLevel(request.getMinOrderQuantity())
                .maxStockLevel(request.getMaxOrderQuantity())
                .reorderPoint(request.getReorderPoint())
                .reorderQuantity(request.getEconomicOrderQuantity())
                .weight(request.getWeight())
                .dimensions(request.getDimensions())
                .trackSerials(request.getIsSerialized())
                .trackLots(request.getIsLotTracked())
                .trackExpiry(request.getIsExpiryTracked())
                .isActive(request.getStatus() == null || "ACTIVE".equals(request.getStatus()))
                .tenantId(tenantId)
                .build();
        
        Product savedProduct = productRepository.save(product);
        log.info("Product created successfully with ID: {}", savedProduct.getId());
        
        return mapToProductResponse(savedProduct);
    }

    @Transactional
    @CachePut(value = "product-cache", key = "#tenantId + ':' + #productId")
    @CacheEvict(value = "inventory-cache", allEntries = true)
    public ProductResponse updateProduct(UUID productId, UpdateProductRequest request, String tenantId) {
        log.info("Updating product with ID: {} for tenant: {}", productId, tenantId);
        
        Product product = productRepository.findByIdAndTenantId(productId, tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with ID: " + productId));
        
        validateUpdateProductRequest(request);
        
        // Check if SKU is being changed and if new SKU already exists
        if (!product.getSku().equals(request.getSku()) && 
            productRepository.existsBySkuAndTenantId(request.getSku(), tenantId)) {
            throw new BusinessException("Product with SKU '" + request.getSku() + "' already exists");
        }
        
        // Update fields
        product.setSku(request.getSku());
        product.setName(request.getName());
        product.setDescription(request.getDescription());
        product.setUnitOfMeasure(request.getUnitOfMeasure());
        product.setCostingMethod(request.getCostingMethod());
        product.setStandardCost(request.getStandardCost());
        product.setSellingPrice(request.getListPrice());
        product.setMinStockLevel(request.getMinOrderQuantity());
        product.setMaxStockLevel(request.getMaxOrderQuantity());
        product.setReorderPoint(request.getReorderPoint());
        product.setReorderQuantity(request.getEconomicOrderQuantity());
        product.setWeight(request.getWeight());
        product.setDimensions(request.getDimensions());
        product.setTrackSerials(request.getIsSerialized());
        product.setTrackLots(request.getIsLotTracked());
        product.setTrackExpiry(request.getIsExpiryTracked());
        product.setIsActive(request.getStatus() == null || "ACTIVE".equals(request.getStatus()));
        
        // Update brand if provided
        if (request.getBrandId() != null) {
            ProductBrand brand = productBrandRepository.findByIdAndTenantId(request.getBrandId(), tenantId)
                    .orElseThrow(() -> new ResourceNotFoundException("Brand not found with ID: " + request.getBrandId()));
            product.setBrand(brand);
        } else {
            product.setBrand(null);
        }
        
        // Update category if provided
        if (request.getCategoryId() != null) {
            ProductCategory category = productCategoryRepository.findByIdAndTenantId(request.getCategoryId(), tenantId)
                    .orElseThrow(() -> new ResourceNotFoundException("Category not found with ID: " + request.getCategoryId()));
            product.setCategory(category);
        } else {
            product.setCategory(null);
        }
        
        Product updatedProduct = productRepository.save(product);
        log.info("Product updated successfully with ID: {}", updatedProduct.getId());
        
        return mapToProductResponse(updatedProduct);
    }

    @Transactional
    @CacheEvict(value = {"product-cache", "inventory-cache"}, allEntries = true)
    public void deleteProduct(UUID productId, String tenantId) {
        log.info("Deleting product with ID: {} for tenant: {}", productId, tenantId);
        
        Product product = productRepository.findByIdAndTenantId(productId, tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with ID: " + productId));
        
        // Check if product can be deleted (no active stock, orders, etc.)
        if (productRepository.hasActiveStock(productId, tenantId)) {
            throw new BusinessException("Cannot delete product with active stock");
        }
        
        if (productRepository.hasActiveOrders(productId, tenantId)) {
            throw new BusinessException("Cannot delete product with active orders");
        }
        
        productRepository.delete(product);
        log.info("Product deleted successfully with ID: {}", productId);
    }

    @Transactional
    @CacheEvict(value = {"product-cache", "inventory-cache"}, allEntries = true)
    public void updateProductStatus(UUID productId, String status, String tenantId) {
        log.info("Updating product status to: {} for product ID: {} and tenant: {}", status, productId, tenantId);
        
        Product product = productRepository.findByIdAndTenantId(productId, tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with ID: " + productId));
        
        product.setIsActive("ACTIVE".equals(status));
        productRepository.save(product);
        log.info("Product status updated successfully to: {}", status);
    }

    @Transactional(readOnly = true)
    @Cacheable(value = "product-cache", key = "#tenantId + ':category:' + #categoryId")
    public List<ProductResponse> getProductsByCategory(UUID categoryId, String tenantId) {
        log.debug("Getting products by category ID: {} for tenant: {}", categoryId, tenantId);
        
        List<Product> products = productRepository.findByCategoryIdAndTenantId(categoryId, tenantId);
        return products.stream()
                .map(this::mapToProductResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    @Cacheable(value = "product-cache", key = "#tenantId + ':brand:' + #brandId")
    public List<ProductResponse> getProductsByBrand(UUID brandId, String tenantId) {
        log.debug("Getting products by brand ID: {} for tenant: {}", brandId, tenantId);
        
        List<Product> products = productRepository.findByBrandIdAndTenantId(brandId, tenantId);
        return products.stream()
                .map(this::mapToProductResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    @Cacheable(value = "product-cache", key = "#tenantId + ':low-stock'")
    public List<ProductResponse> getLowStockProducts(String tenantId) {
        log.debug("Getting low stock products for tenant: {}", tenantId);
        
        List<Product> products = productRepository.findLowStockProducts(tenantId);
        return products.stream()
                .map(this::mapToProductResponse)
                .collect(Collectors.toList());
    }

    private void validateCreateProductRequest(CreateProductRequest request) {
        if (request.getSku() == null || request.getSku().trim().isEmpty()) {
            throw new BusinessException("SKU is required");
        }
        if (request.getName() == null || request.getName().trim().isEmpty()) {
            throw new BusinessException("Product name is required");
        }
        if (request.getUnitOfMeasure() == null || request.getUnitOfMeasure().trim().isEmpty()) {
            throw new BusinessException("Unit of measure is required");
        }
        if (request.getStandardCost() != null && request.getStandardCost().compareTo(BigDecimal.ZERO) < 0) {
            throw new BusinessException("Standard cost cannot be negative");
        }
        if (request.getListPrice() != null && request.getListPrice().compareTo(BigDecimal.ZERO) < 0) {
            throw new BusinessException("List price cannot be negative");
        }
    }

    private void validateUpdateProductRequest(UpdateProductRequest request) {
        if (request.getSku() == null || request.getSku().trim().isEmpty()) {
            throw new BusinessException("SKU is required");
        }
        if (request.getName() == null || request.getName().trim().isEmpty()) {
            throw new BusinessException("Product name is required");
        }
        if (request.getUnitOfMeasure() == null || request.getUnitOfMeasure().trim().isEmpty()) {
            throw new BusinessException("Unit of measure is required");
        }
        if (request.getStandardCost() != null && request.getStandardCost().compareTo(BigDecimal.ZERO) < 0) {
            throw new BusinessException("Standard cost cannot be negative");
        }
        if (request.getListPrice() != null && request.getListPrice().compareTo(BigDecimal.ZERO) < 0) {
            throw new BusinessException("List price cannot be negative");
        }
    }

    /**
     * Helper method to convert search parameters to LIKE patterns.
     * Returns null if input is null or empty, otherwise returns lowercase string wrapped with % wildcards.
     */
    private static String likeOrNull(String s) {
        if (s == null || s.trim().isEmpty()) {
            return null;
        }
        return "%" + s.trim().toLowerCase() + "%";
    }

    private ProductResponse mapToProductResponse(Product product) {
        return ProductResponse.builder()
                .id(product.getId())
                .sku(product.getSku())
                .name(product.getName())
                .description(product.getDescription())
                .brandId(product.getBrand() != null ? product.getBrand().getId() : null)
                .brandName(product.getBrand() != null ? product.getBrand().getName() : null)
                .categoryId(product.getCategory() != null ? product.getCategory().getId() : null)
                .categoryName(product.getCategory() != null ? product.getCategory().getName() : null)
                .unitOfMeasure(product.getUnitOfMeasure())
                .costingMethod(product.getCostingMethod() != null ? product.getCostingMethod().name() : null)
                .standardCost(product.getStandardCost())
                .listPrice(product.getSellingPrice())
                .minOrderQuantity(product.getMinStockLevel())
                .maxOrderQuantity(product.getMaxStockLevel())
                .reorderPoint(product.getReorderPoint())
                .economicOrderQuantity(product.getReorderQuantity())
                .leadTimeDays(null) // Not available in entity
                .isSerialized(product.getTrackSerials())
                .isLotTracked(product.getTrackLots())
                .isExpiryTracked(product.getTrackExpiry())
                .shelfLifeDays(null) // Not available in entity
                .weight(product.getWeight())
                .dimensions(product.getDimensions())
                .status(product.isActive() ? "ACTIVE" : "INACTIVE")
                .createdAt(product.getCreatedAt())
                .updatedAt(product.getUpdatedAt())
                .build();
    }
}
