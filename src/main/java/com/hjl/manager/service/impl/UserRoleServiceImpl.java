package com.hjl.manager.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hjl.manager.entity.UserRole;
import com.hjl.manager.mapper.UserRoleMapper;
import com.hjl.manager.service.UserRoleService;
import org.springframework.stereotype.Service;

/**
 * 用户角色关联Service实现类
 */
@Service
public class UserRoleServiceImpl extends ServiceImpl<UserRoleMapper, UserRole> implements UserRoleService {

    @Override
    public java.util.List<Long> getRoleIdsByUserId(Long userId) {
        // 查询用户角色关联
        com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<UserRole> queryWrapper = new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<>();
        queryWrapper.eq("user_id", userId);
        java.util.List<UserRole> userRoles = this.list(queryWrapper);
        
        // 提取角色ID列表
        return userRoles.stream().map(UserRole::getRoleId).collect(java.util.stream.Collectors.toList());
    }
}

