package com.zpark.mapper;

import com.zpark.entity.Role;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Set;

@Mapper
public interface RoleMapper {

    Set<Role> findRolesByUserId(@Param("userId") Integer userId);
}
