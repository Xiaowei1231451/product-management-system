package com.wei.uaa.repository;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.wei.uaa.entity.Role;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface RoleRepository extends BaseMapper<Role> {
}