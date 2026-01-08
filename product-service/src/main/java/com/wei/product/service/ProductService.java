package com.wei.product.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.wei.common.exception.BusinessException;
import com.wei.product.dto.ProductCreateRequest;
import com.wei.product.dto.ProductUpdateRequest;
import com.wei.product.entity.Product;
import com.wei.product.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ProductService extends ServiceImpl<ProductRepository, Product> {
    
    private final ProductRepository productRepository;
    
    public IPage<Product> getProducts(int page, int size, String keyword, String category) {
        Page<Product> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<Product> queryWrapper = new LambdaQueryWrapper<>();
        
        if (keyword != null && !keyword.isEmpty()) {
            queryWrapper.and(wrapper -> wrapper
                    .like(Product::getName, keyword)
                    .or()
                    .like(Product::getDescription, keyword)
            );
        }
        
        if (category != null && !category.isEmpty()) {
            queryWrapper.eq(Product::getCategory, category);
        }
        
        queryWrapper.orderByDesc(Product::getCreatedAt);
        
        return productRepository.selectPage(pageParam, queryWrapper);
    }
    
    public Product getProductById(Long id) {
        Product product = productRepository.selectById(id);
        if (product == null) {
            throw new BusinessException("产品不存在");
        }
        return product;
    }
    
    @Transactional
    public Product createProduct(ProductCreateRequest request) {
        Product product = new Product();
        product.setName(request.getName());
        product.setDescription(request.getDescription());
        product.setPrice(request.getPrice());
        product.setStock(request.getStock());
        product.setCategory(request.getCategory());
        product.setImageUrl(request.getImageUrl());
        
        productRepository.insert(product);
        return product;
    }
    
    @Transactional
    public Product updateProduct(Long id, ProductUpdateRequest request) {
        Product product = getProductById(id);
        
        if (request.getName() != null) {
            product.setName(request.getName());
        }
        if (request.getDescription() != null) {
            product.setDescription(request.getDescription());
        }
        if (request.getPrice() != null) {
            product.setPrice(request.getPrice());
        }
        if (request.getStock() != null) {
            product.setStock(request.getStock());
        }
        if (request.getCategory() != null) {
            product.setCategory(request.getCategory());
        }
        if (request.getImageUrl() != null) {
            product.setImageUrl(request.getImageUrl());
        }
        
        productRepository.updateById(product);
        return product;
    }
    
    @Transactional
    public void deleteProduct(Long id) {
        Product product = getProductById(id);
        productRepository.deleteById(id);
    }
}