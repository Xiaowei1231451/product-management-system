package com.wei.product.repository;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.wei.product.entity.Product;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ProductRepository extends BaseMapper<Product> {
}