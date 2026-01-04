package com.hjl.manager.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hjl.manager.annotation.PreAuthorize;
import com.hjl.manager.entity.User;
import com.hjl.manager.service.UserService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/user")
@Api(tags = "用户管理")
public class UserController {

    @Autowired
    private UserService userService;
    
    // 文件上传路径，从配置文件读取或使用默认�?
    // 使用相对路径，确保文件保存到项目目录下的uploads目录
    @Value("${upload.path:./uploads}")
    private String uploadPath;
    
    // 头像URL前缀，用于返回给前端的完整URL
    @Value("${avatar.url.prefix:http://localhost:8080/uploads/}")
    private String avatarUrlPrefix;

    @ApiOperation("获取用户列表")
    @PreAuthorize("user:list")
    @GetMapping
    public Page<User> list(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String sortField,
            @RequestParam(required = false) String sortOrder) {
        // 创建分页对象
        Page<User> userPage = new Page<>(page, pageSize);
        
        // 创建查询条件
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        
        // 添加排序条件
        if (sortField != null && !sortField.isEmpty()) {
            // 将驼峰命名转换为下划线命名，以匹配数据库字段�?
            String dbField = sortField.replaceAll("([a-z])([A-Z])", "$1_$2").toLowerCase();
            if ("asc".equalsIgnoreCase(sortOrder)) {
                queryWrapper.orderByAsc(dbField);
            } else {
                queryWrapper.orderByDesc(dbField);
            }
        } else {
            // 默认按ID排序
            queryWrapper.orderByAsc("id");
        }
        
        // 查询用户列表，包括角色信�?
        return userService.getUserListWithRole(userPage, queryWrapper);
    }

    @ApiOperation("根据ID获取用户")
    @PreAuthorize("user:list")
    @GetMapping("/{id}")
    public User getById(@PathVariable Long id) {
        // 查询用户，包括角色信息       
        return userService.getUserByIdWithRole(id);
    }

    @ApiOperation("新增用户")
    @PreAuthorize("user:add")
    @PostMapping
    public boolean save(@RequestBody User user) {
        // 保存用户，包括角色关系
        return userService.saveUserWithRole(user);
    }

    @ApiOperation("更新用户")
    @PreAuthorize("user:edit")
    @PutMapping
    public boolean update(@RequestBody User user) {
        // 更新用户，包括角色关�?
        return userService.updateUserWithRole(user);
    }

    @ApiOperation("删除用户")
    @PreAuthorize("user:delete")
    @DeleteMapping("/{id}")
    public boolean delete(@PathVariable Long id) {
        // 删除用户，包括角色关�?
        return userService.deleteUserWithRole(id);
    }
    
    @ApiOperation("上传头像")
    @PostMapping("/avatar")
    public String uploadAvatar(@RequestParam("file") MultipartFile file, @RequestParam("userId") Long userId) {
        try {
            // 验证文件是否为空
            if (file.isEmpty()) {
                return "上传失败：文件为空";
            }
            
            // 验证文件类型是否为图片类型
            String contentType = file.getContentType();
            if (contentType == null || !contentType.startsWith("image/")) {
                return "上传失败：请上传图片文件";
            }
            
            // 生成唯一的文件名
            String originalFilename = file.getOriginalFilename();
            String fileExtension = originalFilename != null ? originalFilename.substring(originalFilename.lastIndexOf(".")) : ".jpg";
            String filename = System.currentTimeMillis() + "-" + userId + fileExtension;
            
            // 创建上传目录（如果不存在）
            java.io.File uploadDir = new java.io.File(uploadPath);
            if (!uploadDir.exists()) {
                uploadDir.mkdirs();
            }
            
            // 将文件保存到本地文件系统
            java.io.File dest = new java.io.File(uploadPath + "/" + filename);
            file.transferTo(dest);
            
            // 构建完整的头像URL
            String avatarUrl = avatarUrlPrefix + filename;
            
            // 更新数据库中用户的头像URL
            User user = new User();
            user.setId(userId);
            user.setAvatar(avatarUrl);
            userService.updateById(user);
            
            // 返回成功信息和头像URL
            return avatarUrl;
        } catch (Exception e) {
            e.printStackTrace();
            return "上传失败：" + e.getMessage();
        }
    }

}

