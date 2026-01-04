package com.hjl.manager.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hjl.manager.entity.VideoPlay;
import com.hjl.manager.mapper.VideoPlayMapper;
import com.hjl.manager.service.VideoPlayService;
import org.springframework.stereotype.Service;

/**
 * 视频播放记录Service实现类，用于操作视频播放记录数据
 */
@Service
public class VideoPlayServiceImpl extends ServiceImpl<VideoPlayMapper, VideoPlay> implements VideoPlayService {

}

