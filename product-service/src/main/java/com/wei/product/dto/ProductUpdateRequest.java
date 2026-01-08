package com.wei.product.dto;

import lombok.Data;

import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

@Data
public class ProductUpdateRequest {
    
    @Size(max = 200, message = "产品名称长度不能超过200个字符")
    private String name;
    
    @Size(max = 1000, message = "产品描述长度不能超过1000个字符")
    private String description;
    
    @Positive(message = "产品价格必须大于0")
    private BigDecimal price;
    
    private Integer stock;
    
    @Size(max = 100, message = "产品分类长度不能超过100个字符")
    private String category;
    
    @Size(max = 500, message = "图片URL长度不能超过500个字符")
    private String imageUrl;
}