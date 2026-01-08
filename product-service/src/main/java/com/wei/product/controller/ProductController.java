package com.wei.product.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.wei.common.model.Result;
import com.wei.product.dto.ProductCreateRequest;
import com.wei.product.dto.ProductUpdateRequest;
import com.wei.product.entity.Product;
import com.wei.product.service.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

@Tag(name = "产品管理", description = "产品管理相关接口")
@RestController
@RequestMapping("/products")
@RequiredArgsConstructor
@Validated
@SecurityRequirement(name = "bearerAuth")
public class ProductController {
    
    private final ProductService productService;
    
    @Operation(summary = "获取产品列表", description = "分页获取产品列表，支持关键词搜索和分类筛选")
    @GetMapping
    public Result<IPage<Product>> getProducts(
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") int page,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") int size,
            @Parameter(description = "搜索关键词") @RequestParam(required = false) String keyword,
            @Parameter(description = "产品分类") @RequestParam(required = false) String category) {
        IPage<Product> products = productService.getProducts(page, size, keyword, category);
        return Result.success(products);
    }
    
    @Operation(summary = "获取产品详情", description = "根据ID获取产品详细信息")
    @GetMapping("/{id}")
    public Result<Product> getProductById(
            @Parameter(description = "产品ID") @PathVariable Long id) {
        Product product = productService.getProductById(id);
        return Result.success(product);
    }
    
    @Operation(summary = "创建产品", description = "创建新产品，需要EDITOR或PRODUCT_ADMIN权限")
    @PostMapping
    @PreAuthorize("hasAnyRole('EDITOR', 'PRODUCT_ADMIN')")
    public Result<Product> createProduct(@Valid @RequestBody ProductCreateRequest request) {
        Product product = productService.createProduct(request);
        return Result.success(product);
    }
    
    @Operation(summary = "更新产品", description = "更新产品信息，需要EDITOR或PRODUCT_ADMIN权限")
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('EDITOR', 'PRODUCT_ADMIN')")
    public Result<Product> updateProduct(
            @Parameter(description = "产品ID") @PathVariable Long id,
            @Valid @RequestBody ProductUpdateRequest request) {
        Product product = productService.updateProduct(id, request);
        return Result.success(product);
    }
    
    @Operation(summary = "删除产品", description = "删除产品，需要PRODUCT_ADMIN权限")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('PRODUCT_ADMIN')")
    public Result<Void> deleteProduct(
            @Parameter(description = "产品ID") @PathVariable Long id) {
        productService.deleteProduct(id);
        return Result.success();
    }
}