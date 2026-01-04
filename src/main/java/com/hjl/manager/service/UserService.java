package com.hjl.manager.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hjl.manager.entity.User;

/**
 * 用户服务接口
 */
public interface UserService extends IService<User> {

    /**
     * 根据用户名获取用户
     */
    User getByUsername(String username);

    /**
     * 根据用户ID获取用户及其角色
     */
    User getUserByIdWithRole(Long id);
    
    /**
     * 修改密码
     */
    boolean changePassword(String username, String oldPassword, String newPassword);
    
    /**
     * 获取用户列表并包含角色信息
     */
    com.baomidou.mybatisplus.extension.plugins.pagination.Page<User> getUserListWithRole(com.baomidou.mybatisplus.extension.plugins.pagination.Page<User> page, com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<User> queryWrapper);
    
    /**
     * 保存用户并设置角色
     */
    boolean saveUserWithRole(User user);
    
    /**
     * 更新用户并设置角色
     */
    boolean updateUserWithRole(User user);
    
    /**
     * 删除用户并删除关联的角色
     */
    boolean deleteUserWithRole(Long id);
}

