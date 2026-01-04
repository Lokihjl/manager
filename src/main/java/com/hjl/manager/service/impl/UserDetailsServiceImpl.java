package com.hjl.manager.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.hjl.manager.entity.User;
import com.hjl.manager.entity.UserRole;
import com.hjl.manager.mapper.UserMapper;
import com.hjl.manager.mapper.UserRoleMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 用户详情服务实现类
 */
@Service
public class UserDetailsServiceImpl implements UserDetailsService {

    private static final Logger log = LoggerFactory.getLogger(UserDetailsServiceImpl.class);

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private UserRoleMapper userRoleMapper;

    /**
     * 根据用户名加载用户详情
     * @param username 用户名
     * @return 用户详情
     * @throws UsernameNotFoundException 用户名不存在异常
     */
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        log.info("UserDetailsServiceImpl.loadUserByUsername被调用");
        log.info("请求的用户名: {}", username);
        
        try {
            // 根据用户名查询用户
            QueryWrapper<User> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("username", username);
            User user = userMapper.selectOne(queryWrapper);
            
            if (user == null) {
                log.error("用户名不存在: {}", username);
                throw new UsernameNotFoundException("用户名不存在: " + username);
            }
            
            log.info("用户名验证通过: {}", username);
            
            // 查询用户角色
            List<UserRole> userRoles = userRoleMapper.selectList(new QueryWrapper<UserRole>().eq("user_id", user.getId()));
            log.info("用户角色数量: {}", userRoles.size());
            
            // 构建UserDetails对象
            return org.springframework.security.core.userdetails.User.builder()
                    .username(user.getUsername())
                    .password(user.getPassword())
                    .roles(userRoles.stream().map(ur -> String.valueOf(ur.getRoleId())).toArray(String[]::new))
                    .build();
        } catch (Exception e) {
            log.error("加载用户详情失败: {}", e.getMessage());
            throw new UsernameNotFoundException("加载用户详情失败: " + e.getMessage());
        }
    }
}
