package com.hjl.manager.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hjl.manager.entity.Menu;
import com.hjl.manager.mapper.MenuMapper;
import com.hjl.manager.service.MenuService;
import com.hjl.manager.service.UserRoleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class MenuServiceImpl extends ServiceImpl<MenuMapper, Menu> implements MenuService {

    @Autowired
    private UserRoleService userRoleService;

    @Override
    public List<Menu> getMenusByRoleId(Long roleId) {
        return baseMapper.selectMenusByRoleId(roleId);
    }

    @Override
    public List<Menu> buildMenuTree(List<Menu> menus) {
        // 构建菜单树
        Map<Long, Menu> menuMap = new HashMap<>();
        List<Menu> rootMenus = new ArrayList<>();

        // 将所有菜单放入map中
        for (Menu menu : menus) {
            menu.setChildren(new ArrayList<>());
            menuMap.put(menu.getId(), menu);
        }

        // 构建树形结构
        for (Menu menu : menus) {
            if (menu.getParentId() == null || menu.getParentId() == 0) {
                // 根菜单
                rootMenus.add(menu);
            } else {
                // 子菜单
                Menu parent = menuMap.get(menu.getParentId());
                if (parent != null) {
                    parent.getChildren().add(menu);
                }
            }
        }

        // 对菜单进行排序
        sortMenuTree(rootMenus);

        return rootMenus;
    }

    @Override
    public List<Menu> getMenusByUserId(Long userId) {
        // 查询用户的角色ID列表
        List<Long> roleIds = userRoleService.getRoleIdsByUserId(userId);
        if (roleIds == null || roleIds.isEmpty()) {
            return new ArrayList<>();
        }

        // 查询所有角色的菜单
        Set<Menu> menuSet = new HashSet<>();
        for (Long roleId : roleIds) {
            List<Menu> menus = getMenusByRoleId(roleId);
            menuSet.addAll(menus);
        }

        // 构建菜单树
        return buildMenuTree(new ArrayList<>(menuSet));
    }

    /**
     * 对菜单树进行排序
     */
    private void sortMenuTree(List<Menu> menus) {
        // 先按sort字段排序
        menus.sort(Comparator.comparingInt(Menu::getSort));

        // 递归对子菜单排序
        for (Menu menu : menus) {
            if (menu.getChildren() != null && !menu.getChildren().isEmpty()) {
                sortMenuTree(menu.getChildren());
            }
        }
    }
}