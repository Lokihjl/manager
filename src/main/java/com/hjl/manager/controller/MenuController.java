package com.hjl.manager.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hjl.manager.entity.Menu;
import com.hjl.manager.service.MenuService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/menu")
@Api(tags = "菜单管理")
public class MenuController {

    @Autowired
    private MenuService menuService;

    @ApiOperation("获取菜单列表")
    @GetMapping
    public List<Menu> list() {
        return menuService.list();
    }

    @ApiOperation("分页获取菜单列表")
    @GetMapping("/page")
    public Page<Menu> page(@RequestParam(defaultValue = "1") Integer current, @RequestParam(defaultValue = "10") Integer size) {
        return menuService.page(new Page<>(current, size));
    }

    @ApiOperation("根据ID获取菜单")
    @GetMapping("/{id}")
    public Menu getById(@PathVariable Long id) {
        return menuService.getById(id);
    }

    @ApiOperation("新增菜单")
    @PostMapping
    public boolean save(@RequestBody Menu menu) {
        return menuService.save(menu);
    }

    @ApiOperation("更新菜单")
    @PutMapping
    public boolean update(@RequestBody Menu menu) {
        return menuService.updateById(menu);
    }

    @ApiOperation("删除菜单")
    @DeleteMapping("/{id}")
    public boolean delete(@PathVariable Long id) {
        return menuService.removeById(id);
    }

    @ApiOperation("根据用户ID获取菜单树")
    @GetMapping("/tree/{userId}")
    public List<Menu> getMenuTreeByUserId(@PathVariable Long userId) {
        return menuService.getMenusByUserId(userId);
    }

}

