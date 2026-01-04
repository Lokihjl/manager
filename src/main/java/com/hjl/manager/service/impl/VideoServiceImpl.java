package com.hjl.manager.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hjl.manager.entity.Video;
import com.hjl.manager.mapper.VideoMapper;
import com.hjl.manager.service.VideoService;
import org.springframework.stereotype.Service;

/**
 * 视频Service实现类，用于操作视频数据
 */
@Service
public class VideoServiceImpl extends ServiceImpl<VideoMapper, Video> implements VideoService {

}

