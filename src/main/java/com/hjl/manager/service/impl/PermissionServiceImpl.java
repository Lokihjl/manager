package com.hjl.manager.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hjl.manager.entity.Permission;
import com.hjl.manager.mapper.PermissionMapper;
import com.hjl.manager.service.PermissionService;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class PermissionServiceImpl extends ServiceImpl<PermissionMapper, Permission> implements PermissionService {

    @Override
    public boolean savePermission(Permission permission) {
        // 保存权限基本信息
        return this.save(permission);
    }
    
    @Override
    public boolean updatePermission(Permission permission) {
        // 更新权限基本信息
        return this.updateById(permission);
    }
    
    @Override
    public boolean deletePermission(Long id) {
        // 删除权限
        return this.removeById(id);
    }
    
    @Override
    public Permission getPermissionById(Long id) {
        // 根据ID获取权限
        return this.getById(id);
    }
    
    @Override
    public Page<Permission> getPermissionList(int current, int size) {
        // 分页获取权限列表
        return this.page(new Page<>(current, size));
    }
    
    @Override
    public List<Permission> getPermissionTree() {
        // 获取所有权限
        List<Permission> allPermissions = this.list();
        
        // 构建权限树
        return buildPermissionTree(allPermissions);
    }
    
    @Override
    public List<Permission> getPermissionsByType(Integer type) {
        // 根据类型获取权限列表
        QueryWrapper<Permission> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("type", type);
        return this.list(queryWrapper);
    }
    
    /**
     * 构建权限树
     */
    private List<Permission> buildPermissionTree(List<Permission> permissions) {
        // 用于存储权限树
        List<Permission> permissionTree = new ArrayList<>();
        
        // 用于存储权限映射，方便查找父权限
        Map<Long, Permission> permissionMap = new HashMap<>();
        
        // 初始化权限映射
        for (Permission permission : permissions) {
            permission.setChildren(new ArrayList<>());
            permissionMap.put(permission.getId(), permission);
        }
        
        // 构建树形结构
        for (Permission permission : permissions) {
            Long parentId = permission.getParentId();
            if (parentId == null || parentId == 0) {
                // 根权限，直接添加到树中
                permissionTree.add(permission);
            } else {
                // 非根权限，添加到父权限的子权限列表中
                Permission parentPermission = permissionMap.get(parentId);
                if (parentPermission != null) {
                    parentPermission.getChildren().add(permission);
                }
            }
        }
        
        return permissionTree;
    }
}