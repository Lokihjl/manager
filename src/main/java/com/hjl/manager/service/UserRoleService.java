package com.hjl.manager.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hjl.manager.entity.UserRole;

/**
 * 用户角色关联Service接口
 */
public interface UserRoleService extends IService<UserRole> {
    
    /**
     * 根据用户ID获取角色ID列表
     * @param userId 用户ID
     * @return 角色ID列表
     */
    java.util.List<Long> getRoleIdsByUserId(Long userId);
}

