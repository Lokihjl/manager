package com.hjl.manager.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hjl.manager.entity.User;
import com.hjl.manager.mapper.MenuMapper;
import com.hjl.manager.mapper.PermissionMapper;
import com.hjl.manager.mapper.RoleMapper;
import com.hjl.manager.mapper.UserMapper;
import com.hjl.manager.service.DashboardService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.Month;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 仪表盘服务实现类，提供系统统计数据
 */
@Service
public class DashboardServiceImpl implements DashboardService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private RoleMapper roleMapper;

    @Autowired
    private MenuMapper menuMapper;

    @Autowired
    private PermissionMapper permissionMapper;

    /**
     * 获取系统统计数据
     */
    @Override
    public Map<String, Object> getStats() {
        Map<String, Object> stats = new HashMap<>();
        
        // 获取用户总数
        long userCount = userMapper.selectCount(null);
        
        // 获取角色总数
        long roleCount = roleMapper.selectCount(null);
        
        // 获取菜单总数
        long menuCount = menuMapper.selectCount(null);
        
        // 获取权限总数
        long permissionCount = permissionMapper.selectCount(null);
        
        stats.put("userCount", userCount);
        stats.put("roleCount", roleCount);
        stats.put("menuCount", menuCount);
        stats.put("permissionCount", permissionCount);
        
        return stats;
    }

    /**
     * 获取用户增长趋势数据
     */
    @Override
    public Map<String, Object> getUserGrowth() {
        Map<String, Object> growthData = new HashMap<>();
        
        // 获取最近6个月的用户增长数据
        LocalDateTime now = LocalDateTime.now();
        Map<String, Integer> monthlyGrowth = new HashMap<>();
        
        // 初始化最近6个月的月份
        for (int i = 5; i >= 0; i--) {
            LocalDateTime monthTime = now.minusMonths(i);
            String monthKey = monthTime.getMonth().name();
            monthlyGrowth.put(monthKey, 0);
        }
        
        // 查询所有用户的创建时间
        List<User> users = userMapper.selectList(null);
        
        // 按月份统计用户数量
        for (User user : users) {
            if (user.getCreateTime() != null) {
                LocalDateTime createTime = user.getCreateTime();
                String monthKey = createTime.getMonth().name();
                if (monthlyGrowth.containsKey(monthKey)) {
                    monthlyGrowth.put(monthKey, monthlyGrowth.get(monthKey) + 1);
                }
            }
        }
        
        growthData.put("months", monthlyGrowth.keySet());
        growthData.put("counts", monthlyGrowth.values());
        
        return growthData;
    }
}