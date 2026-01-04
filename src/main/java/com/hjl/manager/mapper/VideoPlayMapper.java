package com.hjl.manager.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hjl.manager.entity.VideoPlay;
import org.apache.ibatis.annotations.Mapper;

/**
 * 视频播放记录Mapper接口，用于操作视频播放记录数据
 */
@Mapper
public interface VideoPlayMapper extends BaseMapper<VideoPlay> {

}

