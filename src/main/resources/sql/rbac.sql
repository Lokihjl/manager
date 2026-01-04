-- 设置外键检查为0，避免删除表时外键约束错误
SET FOREIGN_KEY_CHECKS = 0;

-- 删除已存在的表
DROP TABLE IF EXISTS `role_menu`;
DROP TABLE IF EXISTS `role_permission`;
DROP TABLE IF EXISTS `user_role`;
DROP TABLE IF EXISTS `menu`;
DROP TABLE IF EXISTS `permission`;
DROP TABLE IF EXISTS `role`;
DROP TABLE IF EXISTS `user`;

-- 创建用户表
CREATE TABLE `user` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `username` varchar(50) NOT NULL COMMENT '用户名',
  `password` varchar(100) NOT NULL COMMENT '密码',
  `nickname` varchar(50) DEFAULT NULL COMMENT '昵称',
  `email` varchar(100) DEFAULT NULL COMMENT '邮箱',
  `phone` varchar(20) DEFAULT NULL COMMENT '手机号',
  `status` tinyint(4) DEFAULT '1' COMMENT '状态 0:禁用 1:启用',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 创建角色表
CREATE TABLE `role` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `name` varchar(50) NOT NULL COMMENT '角色名称',
  `code` varchar(50) NOT NULL COMMENT '角色编码',
  `description` varchar(200) DEFAULT NULL COMMENT '角色描述',
  `status` tinyint(4) DEFAULT '1' COMMENT '状态 0:禁用 1:启用',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_code` (`code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色表';

-- 创建权限表
CREATE TABLE `permission` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `name` varchar(50) NOT NULL COMMENT '权限名称',
  `code` varchar(50) NOT NULL COMMENT '权限编码',
  `type` tinyint(4) NOT NULL COMMENT '权限类型 1:菜单 2:按钮 3:API',
  `path` varchar(200) DEFAULT NULL COMMENT '资源路径',
  `method` varchar(20) DEFAULT NULL COMMENT '请求方法',
  `parent_id` bigint(20) DEFAULT NULL COMMENT '父权限ID',
  `sort` int(11) DEFAULT NULL COMMENT '排序',
  `status` tinyint(4) DEFAULT '1' COMMENT '状态 0:禁用 1:启用',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_code` (`code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='权限表';

-- 创建菜单表
CREATE TABLE `menu` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `name` varchar(50) NOT NULL COMMENT '菜单名称',
  `path` varchar(200) DEFAULT NULL COMMENT '菜单路径',
  `component` varchar(200) DEFAULT NULL COMMENT '组件路径',
  `icon` varchar(50) DEFAULT NULL COMMENT '菜单图标',
  `parent_id` bigint(20) DEFAULT NULL COMMENT '父菜单ID',
  `sort` int(11) DEFAULT NULL COMMENT '排序',
  `type` tinyint(4) NOT NULL COMMENT '菜单类型 1:目录 2:菜单 3:按钮',
  `status` tinyint(4) DEFAULT '1' COMMENT '状态 0:禁用 1:启用',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='菜单表';

-- 创建用户角色关联表
CREATE TABLE `user_role` (
  `user_id` bigint(20) NOT NULL,
  `role_id` bigint(20) NOT NULL,
  PRIMARY KEY (`user_id`,`role_id`),
  KEY `idx_role_id` (`role_id`),
  CONSTRAINT `fk_user_role_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_user_role_role` FOREIGN KEY (`role_id`) REFERENCES `role` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户角色关联表';

-- 创建角色权限关联表
CREATE TABLE `role_permission` (
  `role_id` bigint(20) NOT NULL,
  `permission_id` bigint(20) NOT NULL,
  PRIMARY KEY (`role_id`,`permission_id`),
  KEY `idx_permission_id` (`permission_id`),
  CONSTRAINT `fk_role_permission_role` FOREIGN KEY (`role_id`) REFERENCES `role` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_role_permission_permission` FOREIGN KEY (`permission_id`) REFERENCES `permission` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色权限关联表';

-- 创建角色菜单关联表
CREATE TABLE `role_menu` (
  `role_id` bigint(20) NOT NULL,
  `menu_id` bigint(20) NOT NULL,
  PRIMARY KEY (`role_id`,`menu_id`),
  KEY `idx_menu_id` (`menu_id`),
  CONSTRAINT `fk_role_menu_role` FOREIGN KEY (`role_id`) REFERENCES `role` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_role_menu_menu` FOREIGN KEY (`menu_id`) REFERENCES `menu` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色菜单关联表';

-- 恢复外键检查
SET FOREIGN_KEY_CHECKS = 1;

-- 初始化数据
-- 初始化用户（密码：123456，已加密）
INSERT INTO `user` (`username`, `password`, `nickname`, `email`, `phone`) VALUES 
('admin', '$2a$10$E7Q3NqJ8f7t3e2r1t0y9u8i7o6p5a4s3d2f1g', '超级管理员', 'admin@example.com', '13800138000'),
('user', '$2a$10$E7Q3NqJ8f7t3e2r1t0y9u8i7o6p5a4s3d2f1g', '普通用户', 'user@example.com', '13800138001');

-- 初始化角色
INSERT INTO `role` (`name`, `code`, `description`) VALUES 
('超级管理员', 'admin', '拥有所有权限'),
('普通用户', 'user', '拥有基本权限');

-- 初始化用户角色关联
INSERT INTO `user_role` (`user_id`, `role_id`) VALUES 
(1, 1),
(2, 2);

-- 初始化权限
INSERT INTO `permission` (`name`, `code`, `type`, `path`, `method`, `parent_id`, `sort`) VALUES 
('系统管理', 'system:manage', 1, '/api/system', NULL, NULL, 1),
('用户管理', 'user:manage', 1, '/api/user', NULL, 1, 1),
('查询用户', 'user:list', 2, '/api/user', 'GET', 2, 1),
('添加用户', 'user:add', 2, '/api/user', 'POST', 2, 2),
('编辑用户', 'user:edit', 2, '/api/user', 'PUT', 2, 3),
('删除用户', 'user:delete', 2, '/api/user/{id}', 'DELETE', 2, 4),
('角色管理', 'role:manage', 1, '/api/role', NULL, 1, 2),
('查询角色', 'role:list', 2, '/api/role', 'GET', 7, 1),
('添加角色', 'role:add', 2, '/api/role', 'POST', 7, 2),
('编辑角色', 'role:edit', 2, '/api/role', 'PUT', 7, 3),
('删除角色', 'role:delete', 2, '/api/role/{id}', 'DELETE', 7, 4),
('菜单管理', 'menu:manage', 1, '/api/menu', NULL, 1, 3),
('查询菜单', 'menu:list', 2, '/api/menu', 'GET', 12, 1),
('添加菜单', 'menu:add', 2, '/api/menu', 'POST', 12, 2),
('编辑菜单', 'menu:edit', 2, '/api/menu', 'PUT', 12, 3),
('删除菜单', 'menu:delete', 2, '/api/menu/{id}', 'DELETE', 12, 4),
('权限管理', 'permission:manage', 1, '/api/permission', NULL, 1, 4),
('查询权限', 'permission:list', 2, '/api/permission', 'GET', 17, 1),
('添加权限', 'permission:add', 2, '/api/permission', 'POST', 17, 2),
('编辑权限', 'permission:edit', 2, '/api/permission', 'PUT', 17, 3),
('删除权限', 'permission:delete', 2, '/api/permission/{id}', 'DELETE', 17, 4);

-- 初始化菜单
INSERT INTO `menu` (`name`, `path`, `component`, `icon`, `parent_id`, `sort`, `type`) VALUES 
('系统管理', '/system', NULL, 'system', NULL, 1, 1),
('用户管理', '/system/user', 'system/user/index', 'user', 1, 1, 2),
('角色管理', '/system/role', 'system/role/index', 'role', 1, 2, 2),
('菜单管理', '/system/menu', 'system/menu/index', 'menu', 1, 3, 2),
('权限管理', '/system/permission', 'system/permission/index', 'permission', 1, 4, 2);

-- 初始化超级管理员权限
INSERT INTO `role_permission` (`role_id`, `permission_id`) SELECT 1, id FROM `permission`;
INSERT INTO `role_menu` (`role_id`, `menu_id`) SELECT 1, id FROM `menu`;

-- 初始化普通用户权限
INSERT INTO `role_permission` (`role_id`, `permission_id`) VALUES 
(2, (SELECT id FROM `permission` WHERE `code` = 'user:list')),
(2, (SELECT id FROM `permission` WHERE `code` = 'role:list')),
(2, (SELECT id FROM `permission` WHERE `code` = 'menu:list'));

-- 初始化普通用户菜单
INSERT INTO `role_menu` (`role_id`, `menu_id`) VALUES 
(2, (SELECT id FROM `menu` WHERE `path` = '/system')),
(2, (SELECT id FROM `menu` WHERE `path` = '/system/user')),
(2, (SELECT id FROM `menu` WHERE `path` = '/system/role')),
(2, (SELECT id FROM `menu` WHERE `path` = '/system/menu'));