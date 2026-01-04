package com.hjl.manager.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hjl.manager.entity.Permission;
import com.hjl.manager.service.PermissionService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/permission")
@Api(tags = "权限管理")
public class PermissionController {

    @Autowired
    private PermissionService permissionService;

    @ApiOperation("获取权限列表")
    @GetMapping
    public List<Permission> list() {
        return permissionService.list();
    }

    @ApiOperation("获取权限树")
    @GetMapping("/tree")
    public List<Permission> getPermissionTree() {
        return permissionService.getPermissionTree();
    }

    @ApiOperation("分页获取权限列表")
    @GetMapping("/page")
    public Page<Permission> page(@RequestParam(defaultValue = "1") Integer current, @RequestParam(defaultValue = "10") Integer size) {
        return permissionService.getPermissionList(current, size);
    }

    @ApiOperation("根据ID获取权限")
    @GetMapping("/{id}")
    public Permission getById(@PathVariable Long id) {
        return permissionService.getPermissionById(id);
    }

    @ApiOperation("根据类型获取权限列表")
    @GetMapping("/type/{type}")
    public List<Permission> getByType(@PathVariable Integer type) {
        return permissionService.getPermissionsByType(type);
    }

    @ApiOperation("新增权限")
    @PostMapping
    public boolean save(@RequestBody Permission permission) {
        return permissionService.savePermission(permission);
    }

    @ApiOperation("更新权限")
    @PutMapping
    public boolean update(@RequestBody Permission permission) {
        return permissionService.updatePermission(permission);
    }

    @ApiOperation("删除权限")
    @DeleteMapping("/{id}")
    public boolean delete(@PathVariable Long id) {
        return permissionService.deletePermission(id);
    }

}

