package com.hjl.manager.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hjl.manager.entity.Role;
import com.hjl.manager.entity.RolePermission;
import com.hjl.manager.mapper.RoleMapper;
import com.hjl.manager.mapper.RolePermissionMapper;
import com.hjl.manager.service.RoleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RoleServiceImpl extends ServiceImpl<RoleMapper, Role> implements RoleService {

    @Autowired
    private RolePermissionMapper rolePermissionMapper;
    
    @Override
    public boolean saveRoleWithPermissions(Role role, List<Long> permissionIds) {
        // 保存角色基本信息
        boolean saveResult = this.save(role);
        if (saveResult && permissionIds != null && !permissionIds.isEmpty()) {
            // 设置角色权限关联
            this.setRolePermissions(role.getId(), permissionIds);
        }
        return saveResult;
    }
    
    @Override
    public boolean updateRoleWithPermissions(Role role, List<Long> permissionIds) {
        // 更新角色基本信息
        boolean updateResult = this.updateById(role);
        if (updateResult) {
            // 设置角色权限关联
            this.setRolePermissions(role.getId(), permissionIds);
        }
        return updateResult;
    }
    
    @Override
    public boolean deleteRoleWithPermissions(Long id) {
        // 删除角色权限关联
        QueryWrapper<RolePermission> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("role_id", id);
        rolePermissionMapper.delete(queryWrapper);
        
        // 删除角色
        return this.removeById(id);
    }
    
    @Override
    public Role getRoleByIdWithPermissions(Long id) {
        // 查询角色基本信息
        return this.getById(id);
    }
    
    @Override
    public boolean setRolePermissions(Long roleId, List<Long> permissionIds) {
        // 删除原有的角色权限关联
        QueryWrapper<RolePermission> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("role_id", roleId);
        rolePermissionMapper.delete(queryWrapper);
        
        // 添加新的角色权限关联
        if (permissionIds != null && !permissionIds.isEmpty()) {
            for (Long permissionId : permissionIds) {
                RolePermission rolePermission = new RolePermission();
                rolePermission.setRoleId(roleId);
                rolePermission.setPermissionId(permissionId);
                rolePermissionMapper.insert(rolePermission);
            }
        }
        return true;
    }
    
    @Override
    public List<Long> getPermissionIdsByRoleId(Long roleId) {
        // 查询角色的权限ID列表
        QueryWrapper<RolePermission> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("role_id", roleId);
        List<RolePermission> rolePermissions = rolePermissionMapper.selectList(queryWrapper);
        // 提取权限ID列表
        return rolePermissions.stream().map(RolePermission::getPermissionId).collect(java.util.stream.Collectors.toList());
    }
    
    @Override
    public Page<Role> getRoleList(int current, int size) {
        // 分页获取角色列表
        return this.page(new Page<>(current, size));
    }
}