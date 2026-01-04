package com.hjl.manager.controller;

import com.hjl.manager.common.Result;
import com.hjl.manager.entity.Role;
import com.hjl.manager.service.RoleService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 角色控制器
 */
@RestController
@RequestMapping("/api")
@Api(tags = "角色管理")
public class RoleController {

    private static final Logger log = LoggerFactory.getLogger(RoleController.class);

    @Autowired
    private RoleService roleService;

    /**
     * 获取所有角色
     */
    @GetMapping("/role")
    @ApiOperation("获取所有角色")
    public Result<List<Role>> getAllRoles() {
        log.info("RoleController.getAllRoles被调用");
        try {
            List<Role> roles = roleService.list();
            log.info("获取角色数量: {}", roles.size());
            return Result.success(roles, "获取所有角色成功");
        } catch (Exception e) {
            log.error("获取所有角色失败: {}", e.getMessage());
            return Result.error(500, "获取所有角色失败");
        }
    }

    /**
     * 根据ID获取角色
     */
    @GetMapping("/role/{id}")
    @ApiOperation("根据ID获取角色")
    public Result<Role> getRoleById(@PathVariable Long id) {
        log.info("RoleController.getRoleById被调用，角色ID: {}", id);
        try {
            Role role = roleService.getById(id);
            if (role == null) {
                log.error("角色不存在，ID: {}", id);
                return Result.error(404, "角色不存在");
            }
            return Result.success(role, "获取角色成功");
        } catch (Exception e) {
            log.error("获取角色失败: {}", e.getMessage());
            return Result.error(500, "获取角色失败");
        }
    }

    /**
     * 创建角色
     */
    @PostMapping("/role")
    @ApiOperation("创建角色")
    public Result<Role> createRole(@RequestBody Role role) {
        log.info("RoleController.createRole被调用，角色名称: {}", role.getName());
        try {
            boolean success = roleService.save(role);
            if (success) {
                log.info("创建角色成功，角色名称: {}", role.getName());
                return Result.success(role, "创建角色成功");
            } else {
                log.error("创建角色失败，角色名称: {}", role.getName());
                return Result.error(500, "创建角色失败");
            }
        } catch (Exception e) {
            log.error("创建角色失败: {}", e.getMessage());
            return Result.error(500, "创建角色失败");
        }
    }

    /**
     * 更新角色
     */
    @PutMapping("/role/{id}")
    @ApiOperation("更新角色")
    public Result<Role> updateRole(@PathVariable Long id, @RequestBody Role role) {
        log.info("RoleController.updateRole被调用，角色ID: {}", id);
        try {
            role.setId(id);
            boolean success = roleService.updateById(role);
            if (success) {
                log.info("更新角色成功，角色ID: {}", id);
                return Result.success(role, "更新角色成功");
            } else {
                log.error("更新角色失败，角色ID: {}", id);
                return Result.error(500, "更新角色失败");
            }
        } catch (Exception e) {
            log.error("更新角色失败: {}", e.getMessage());
            return Result.error(500, "更新角色失败");
        }
    }

    /**
     * 删除角色
     */
    @DeleteMapping("/role/{id}")
    @ApiOperation("删除角色")
    public Result<String> deleteRole(@PathVariable Long id) {
        log.info("RoleController.deleteRole被调用，角色ID: {}", id);
        try {
            boolean success = roleService.removeById(id);
            if (success) {
                log.info("删除角色成功，角色ID: {}", id);
                return Result.success(null, "删除角色成功");
            } else {
                log.error("删除角色失败，角色ID: {}", id);
                return Result.error(500, "删除角色失败");
            }
        } catch (Exception e) {
            log.error("删除角色失败: {}", e.getMessage());
            return Result.error(500, "删除角色失败");
        }
    }
}