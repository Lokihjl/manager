package com.hjl.manager.service;

import java.util.Map;

/**
 * 仪表盘服务接口，提供系统统计数据
 */
public interface DashboardService {

    /**
     * 获取系统统计数据
     * @return 包含用户数、角色数、菜单数、权限数等统计数据的Map
     */
    Map<String, Object> getStats();

    /**
     * 获取用户增长趋势数据
     * @return 包含用户增长趋势数据的Map
     */
    Map<String, Object> getUserGrowth();
}


