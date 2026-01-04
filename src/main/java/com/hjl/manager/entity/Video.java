package com.hjl.manager.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;

/**
 * 视频实体类，对应 multiple_same_screen_video 表
 */
@Data
@TableName("multiple_same_screen_video")
public class Video implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;
    
    // 添加video_url字段，用于存储在线视频地址
    private String videoUrl;
    
    // 展馆客户端ID
    private String stadiumCid;
    
    // 删除状态：0-未删除，1-已删除
    private Integer del;
}

