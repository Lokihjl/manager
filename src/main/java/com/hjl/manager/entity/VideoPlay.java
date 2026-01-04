package com.hjl.manager.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;

/**
 * 视频播放记录实体类，对应 multiple_same_screen_play 表
 */
@Data
@TableName("multiple_same_screen_play")
public class VideoPlay implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;
    
    /**
     * 视频ID，关联 multiple_same_screen_video 表的 id 字段
     */
    private Long videoId;
    
    private Integer index;
    private Integer del;
    private String title;
    private String playTime;
    private String minioUrl;
    private String command;
}

