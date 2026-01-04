package com.hjl.manager.controller;

import com.hjl.manager.service.DashboardService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * 仪表盘控制器，提供系统统计数�? */
@RestController
@RequestMapping("/api/dashboard")
@Api(tags = "仪表盘管理")
public class DashboardController {

    @Autowired
    private DashboardService dashboardService;

    /**
     * 获取系统统计数据
     */
    @GetMapping("/stats")
    @ApiOperation("获取系统统计数据")
    public Map<String, Object> getStats() {
        return dashboardService.getStats();
    }

    /**
     * 获取用户增长趋势数据
     */
    @GetMapping("/user-growth")
    @ApiOperation("获取用户增长趋势数据")
    public Map<String, Object> getUserGrowth() {
        return dashboardService.getUserGrowth();
    }
}


