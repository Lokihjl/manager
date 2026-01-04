package com.hjl.manager.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hjl.manager.entity.Video;
import org.apache.ibatis.annotations.Mapper;

/**
 * 视频Mapper接口，用于操作视频数据
 */
@Mapper
public interface VideoMapper extends BaseMapper<Video> {

}

