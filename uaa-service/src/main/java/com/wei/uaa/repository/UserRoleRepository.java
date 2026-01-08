package com.wei.uaa.repository;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.wei.uaa.entity.UserRole;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface UserRoleRepository extends BaseMapper<UserRole> {
}