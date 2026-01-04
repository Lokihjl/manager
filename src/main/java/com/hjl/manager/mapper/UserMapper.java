package com.hjl.manager.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hjl.manager.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 用户Mapper接口
 */
@Mapper
public interface UserMapper extends BaseMapper<User> {

    /**
     * 根据用户ID获取用户及其角色
     */
    @Select("SELECT u.*, r.id as role_id, r.name as role_name, r.code as role_code FROM user u LEFT JOIN user_role ur ON u.id = ur.user_id LEFT JOIN role r ON ur.role_id = r.id WHERE u.id = #{id}")
    User selectUserByIdWithRole(Long id);
    
    /**
     * 获取用户列表及其角色信息
     */
    @Select("SELECT u.*, r.id as role_id, r.name as role_name, r.code as role_code FROM user u LEFT JOIN user_role ur ON u.id = ur.user_id LEFT JOIN role r ON ur.role_id = r.id")
    Page<User> selectUserListWithRole(Page<User> page);
}

