package com.hjl.manager.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hjl.manager.entity.Menu;

import java.util.List;

public interface MenuService extends IService<Menu> {

    /**
     * 根据角色ID查询菜单列表
     */
    List<Menu> getMenusByRoleId(Long roleId);

    /**
     * 构建树形菜单
     */
    List<Menu> buildMenuTree(List<Menu> menus);

    /**
     * 根据用户ID查询菜单列表
     */
    List<Menu> getMenusByUserId(Long userId);

}

