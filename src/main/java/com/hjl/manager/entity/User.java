package com.hjl.manager.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.TableField;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 用户实体类
 */
@Data
@TableName("user")
public class User implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;
    private String username;
    private String password;
    private String email;
    private String phone;
    private Integer status;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    
    private String avatar;
    
    // 用户角色ID列表，非数据库字段
    @TableField(exist = false)
    private List<Long> roleIds;
    
    // 用户角色详细信息列表，非数据库字段
    @TableField(exist = false)
    private List<Role> roles;
}

