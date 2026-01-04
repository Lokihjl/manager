package com.hjl.manager.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hjl.manager.entity.Role;
import com.hjl.manager.entity.User;
import com.hjl.manager.entity.UserRole;
import com.hjl.manager.mapper.RoleMapper;
import com.hjl.manager.mapper.UserMapper;
import com.hjl.manager.service.RoleService;
import com.hjl.manager.service.UserRoleService;
import com.hjl.manager.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 用户服务实现类
 */
@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    private static final Logger log = LoggerFactory.getLogger(UserServiceImpl.class);

    @Autowired
    private UserMapper userMapper;
    
    @Autowired
    private UserRoleService userRoleService;
    
    @Autowired
    private RoleService roleService;
    
    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public User getByUsername(String username) {
        return getOne(new QueryWrapper<User>().eq("username", username));
    }

    @Override
    public User getUserByIdWithRole(Long id) {
        return userMapper.selectUserByIdWithRole(id);
    }
    
    @Override
    public boolean changePassword(String username, String oldPassword, String newPassword) {
        // 根据用户名获取用户
        User user = this.getByUsername(username);
        if (user == null) {
            return false;
        }
        
        // 智能密码验证机制
        boolean oldPasswordMatch = false;
        String storedPassword = user.getPassword();
        
        // 检查是否是有效的BCrypt格式（以$2a$、$2b$、$2y$开头）
        if (storedPassword != null && (storedPassword.startsWith("$2a$") || storedPassword.startsWith("$2b$") || storedPassword.startsWith("$2y$"))) {
            // 尝试使用BCryptPasswordEncoder验证密码
            oldPasswordMatch = passwordEncoder.matches(oldPassword, storedPassword);
            if (!oldPasswordMatch) {
                log.warn("BCrypt密码验证失败，用户名: {}", username);
            }
        } else {
            // 如果不是BCrypt格式，直接比较明文密码
            log.warn("数据库密码不是BCrypt格式，使用明文比较，用户名: {}", username);
            oldPasswordMatch = oldPassword.equals(storedPassword);
        }
        
        if (!oldPasswordMatch) {
            return false;
        }
        
        // 使用BCrypt编码新密码
        user.setPassword(passwordEncoder.encode(newPassword));
        return this.updateById(user);
    }
    
    @Override
    public Page<User> getUserListWithRole(Page<User> page, QueryWrapper<User> queryWrapper) {
        // 分页查询用户列表
        Page<User> userPage = this.page(page, queryWrapper);
        
        // 为每个用户加载角色信息
        List<User> users = userPage.getRecords();
        if (users != null && !users.isEmpty()) {
            // 批量获取所有用户的角色信息
            for (User user : users) {
                // 清除可能存在的旧角色数据
                user.setRoleIds(null);
                user.setRoles(null);
                
                List<Long> roleIds = userRoleService.getRoleIdsByUserId(user.getId());
                user.setRoleIds(roleIds);
                
                // 获取角色详细信息
                if (roleIds != null && !roleIds.isEmpty()) {
                    List<Role> roles = new java.util.ArrayList<>();
                    for (Long roleId : roleIds) {
                        Role role = roleService.getById(roleId);
                        if (role != null) {
                            roles.add(role);
                        }
                    }
                    user.setRoles(roles);
                }
            }
        }
        
        return userPage;
    }
    
    @Override
    public boolean saveUserWithRole(User user) {
        // 保存用户
        boolean saved = this.save(user);
        if (saved) {
            // 保存用户角色关联
            List<Long> roleIds = user.getRoleIds();
            if (roleIds != null && !roleIds.isEmpty()) {
                for (Long roleId : roleIds) {
                    UserRole userRole = new UserRole();
                    userRole.setUserId(user.getId());
                    userRole.setRoleId(roleId);
                    userRoleService.save(userRole);
                }
            }
        }
        return saved;
    }
    
    @Override
    public boolean updateUserWithRole(User user) {
        // 更新用户
        boolean updated = this.updateById(user);
        if (updated) {
            // 删除原有的用户角色关联
            QueryWrapper<UserRole> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("user_id", user.getId());
            userRoleService.remove(queryWrapper);
            
            // 添加新的用户角色关联
            List<Long> roleIds = user.getRoleIds();
            if (roleIds != null && !roleIds.isEmpty()) {
                for (Long roleId : roleIds) {
                    UserRole userRole = new UserRole();
                    userRole.setUserId(user.getId());
                    userRole.setRoleId(roleId);
                    userRoleService.save(userRole);
                }
            }
        }
        return updated;
    }
    
    @Override
    public boolean deleteUserWithRole(Long id) {
        // 删除用户角色关联
        QueryWrapper<UserRole> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", id);
        userRoleService.remove(queryWrapper);
        
        // 删除用户
        return this.removeById(id);
    }
}


