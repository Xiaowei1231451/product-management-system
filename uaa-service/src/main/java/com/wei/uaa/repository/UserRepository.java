package com.wei.uaa.repository;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.wei.uaa.entity.User;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface UserRepository extends BaseMapper<User> {
}