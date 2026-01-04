package com.hjl.manager.controller;

import com.hjl.manager.common.Result;
import com.hjl.manager.entity.User;
import com.hjl.manager.service.UserService;
import com.hjl.manager.util.JwtUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 认证控制器
 */
@RestController
@RequestMapping("/api")
@Api(tags = "认证管理")
public class AuthController {

    private static final Logger log = LoggerFactory.getLogger(AuthController.class);

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private UserDetailsService userDetailsService;

    @Autowired
    private UserService userService;

    @Autowired
    private JwtUtil jwtUtil;
    
    @Autowired
    private PasswordEncoder passwordEncoder;

    /**
     * 用户登录
     */
    @PostMapping("/login")
    public Result<Map<String, Object>> login(@RequestBody Map<String, String> loginForm) {
        log.info("AuthController.login()方法被调用！");
        log.info("登录请求开始处理");
        log.info("登录请求参数类型: {}", loginForm.getClass());
        log.info("登录请求参数: {}", loginForm);
        
        // 打印请求参数的所有键值对
        log.debug("登录请求参数详细信息:");
        for (Map.Entry<String, String> entry : loginForm.entrySet()) {
            log.debug("  {}: {}", entry.getKey(), entry.getValue());
        }
        
        String username = loginForm.get("username");
        String password = loginForm.get("password");
        
        log.info("用户名: {}, 密码: {}", username, password);
        log.info("用户名是否为空: {}", (username == null));
        log.info("密码是否为空: {}", (password == null));

        // 直接查询用户，绕过Spring Security认证
        User user = userService.getByUsername(username);
        if (user == null) {
            log.error("登录失败: 用户名不存在，用户名: {}", username);
            return Result.error(401, "登录失败: 用户名或密码不正确");
        }
        
        // 智能密码验证机制
        boolean passwordMatch = false;
        String storedPassword = user.getPassword();
        
        // 检查是否是有效的BCrypt格式（以$2a$、$2b$、$2y$开头）
        if (storedPassword != null && (storedPassword.startsWith("$2a$") || storedPassword.startsWith("$2b$") || storedPassword.startsWith("$2y$"))) {
            // 尝试使用BCryptPasswordEncoder验证密码
            passwordMatch = passwordEncoder.matches(password, storedPassword);
            if (!passwordMatch) {
                log.warn("BCrypt密码验证失败，用户名: {}", username);
            }
        } else {
            // 如果不是BCrypt格式，直接比较明文密码
            log.warn("数据库密码不是BCrypt格式，使用明文比较，用户名: {}", username);
            passwordMatch = password.equals(storedPassword);
        }
        
        if (!passwordMatch) {
            log.error("登录失败: 密码不正确，用户名: {}", username);
            return Result.error(401, "登录失败: 用户名或密码不正确");
        }
        
        log.info("用户名和密码验证通过，用户名: {}", username);
        
        // 生成JWT token
        String token = jwtUtil.generateToken(username);

        // 构建响应
        Map<String, Object> response = new HashMap<>();
        response.put("token", token);
        response.put("user", user);

        log.info("登录成功，用户名: {}", username);
        return Result.success(response, "登录成功");
    }

    /**
     * 获取当前登录用户信息
     */
    @GetMapping("/user/info")
    public Result<User> getUserInfo() {
        log.info("AuthController.getUserInfo()方法被调用！");
        
        // 从上下文获取认证信息
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            log.error("获取用户信息失败: 未认证");
            return Result.error(401, "未认证");
        }

        // 获取用户名
        String username = authentication.getName();
        log.info("获取用户信息，用户名: {}", username);

        // 跳过匿名用户
        if ("anonymousUser".equals(username)) {
            log.error("获取用户信息失败: 匿名用户");
            return Result.error(401, "未认证");
        }

        // 获取用户信息
        User user = userService.getByUsername(username);
        if (user == null) {
            log.error("获取用户信息失败: 用户不存在，用户名: {}", username);
            return Result.error(404, "用户不存在");
        }

        log.info("获取用户信息成功，用户名: {}", username);
        return Result.success(user, "获取用户信息成功");
    }

    /**
     * 用户登出
     */
    @PostMapping("/logout")
    public Result<String> logout() {
        log.info("AuthController.logout()方法被调用！");
        
        // 清除上下文认证信息
        SecurityContextHolder.getContext().setAuthentication(null);
        
        log.info("用户登出成功");
        return Result.success(null, "登出成功");
    }

    /**
     * 修改密码
     */
    @PutMapping("/user/password")
    public Result<String> changePassword(@RequestBody Map<String, String> passwordForm) {
        log.info("AuthController.changePassword()方法被调用！");
        log.info("修改密码请求参数: {}", passwordForm);
        
        String oldPassword = passwordForm.get("oldPassword");
        String newPassword = passwordForm.get("newPassword");
        
        if (oldPassword == null || oldPassword.isEmpty() || newPassword == null || newPassword.isEmpty()) {
            log.error("修改密码失败: 密码不能为空");
            return Result.error(400, "密码不能为空");
        }
        
        // 从上下文获取认证信息
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            log.error("修改密码失败: 未认证");
            return Result.error(401, "未认证");
        }
        
        // 获取用户名
        String username = authentication.getName();
        log.info("修改密码，用户名: {}", username);
        
        // 调用服务层修改密码
        boolean success = userService.changePassword(username, oldPassword, newPassword);
        if (success) {
            log.info("修改密码成功，用户名: {}", username);
            return Result.success(null, "修改密码成功");
        } else {
            log.error("修改密码失败，用户名: {}", username);
            return Result.error(400, "原密码错误或修改失败");
        }
    }
}

