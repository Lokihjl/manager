package com.hjl.manager.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.hjl.manager.entity.Permission;

import java.util.List;

public interface PermissionService extends IService<Permission> {
    
    /**
     * 保存权限
     */
    boolean savePermission(Permission permission);
    
    /**
     * 更新权限
     */
    boolean updatePermission(Permission permission);
    
    /**
     * 删除权限
     */
    boolean deletePermission(Long id);
    
    /**
     * 根据ID获取权限
     */
    Permission getPermissionById(Long id);
    
    /**
     * 分页获取权限列表
     */
    Page<Permission> getPermissionList(int current, int size);
    
    /**
     * 获取权限树列�?     */
    List<Permission> getPermissionTree();
    
    /**
     * 根据类型获取权限列表
     */
    List<Permission> getPermissionsByType(Integer type);

}

