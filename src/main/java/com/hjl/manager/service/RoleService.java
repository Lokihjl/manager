package com.hjl.manager.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.hjl.manager.entity.Role;

import java.util.List;

public interface RoleService extends IService<Role> {
    
    /**
     * 保存角色，包括权限关�?     */
    boolean saveRoleWithPermissions(Role role, List<Long> permissionIds);
    
    /**
     * 更新角色，包括权限关�?     */
    boolean updateRoleWithPermissions(Role role, List<Long> permissionIds);
    
    /**
     * 删除角色，包括权限关�?     */
    boolean deleteRoleWithPermissions(Long id);
    
    /**
     * 根据ID获取角色，包括权限信�?     */
    Role getRoleByIdWithPermissions(Long id);
    
    /**
     * 设置角色权限关联
     */
    boolean setRolePermissions(Long roleId, List<Long> permissionIds);
    
    /**
     * 获取角色的权限ID列表
     */
    List<Long> getPermissionIdsByRoleId(Long roleId);
    
    /**
     * 分页获取角色列表
     */
    Page<Role> getRoleList(int current, int size);

}

