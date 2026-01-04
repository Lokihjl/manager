package com.hjl.manager.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hjl.manager.common.Result;
import com.hjl.manager.entity.Video;
import com.hjl.manager.entity.VideoPlay;
import com.hjl.manager.service.VideoPlayService;
import com.hjl.manager.service.VideoService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 视频控制器，提供视频和视频播放记录的RESTful API
 */
@RestController
@RequestMapping("/api/video")
@Api(tags = "视频管理")
public class VideoController {

    @Autowired
    private VideoService videoService;

    @Autowired
    private VideoPlayService videoPlayService;

    /**
     * 获取视频列表
     */
    @ApiOperation("获取视频列表")
    @GetMapping
    public Result<List<Video>> list(@RequestParam(required = false) Integer del) {
        try {
            // 构建查询条件
            QueryWrapper<Video> queryWrapper = new QueryWrapper<>();
            if (del != null) {
                queryWrapper.eq("del", del);
            }
            // 尝试获取视频列表
            return Result.success(videoService.list(queryWrapper));
        } catch (Exception e) {
            e.printStackTrace();
            // 抛出异常，让全局异常处理器处理
            throw new RuntimeException("获取视频列表失败：" + e.getMessage());
        }
    }

    /**
     * 分页获取视频列表
     */
    @ApiOperation("分页获取视频列表")
    @GetMapping("/page")
    public Result<Page<Video>> page(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Integer del) {
        try {
            Page<Video> videoPage = new Page<>(page, pageSize);
            // 构建查询条件
            QueryWrapper<Video> queryWrapper = new QueryWrapper<>();
            if (del != null) {
                queryWrapper.eq("del", del);
            }
            return Result.success(videoService.page(videoPage, queryWrapper));
        } catch (Exception e) {
            e.printStackTrace();
            // 抛出异常，让全局异常处理器处理
            throw new RuntimeException("获取视频分页列表失败：" + e.getMessage());
        }
    }

    /**
     * 根据ID获取视频
     */
    @ApiOperation("根据ID获取视频")
    @GetMapping("/{id}")
    public Result<Video> getById(@PathVariable Long id) {
        try {
            return Result.success(videoService.getById(id));
        } catch (Exception e) {
            e.printStackTrace();
            // 抛出异常，让全局异常处理器处理
            throw new RuntimeException("根据ID获取视频失败：" + e.getMessage());
        }
    }

    /**
     * 新增视频
     */
    @ApiOperation("新增视频")
    @PostMapping
    public Result<Boolean> save(@RequestBody Video video) {
        try {
            return Result.success(videoService.save(video));
        } catch (Exception e) {
            e.printStackTrace();
            // 抛出异常，让全局异常处理器处理
            throw new RuntimeException("新增视频失败：" + e.getMessage());
        }
    }

    /**
     * 更新视频
     */
    @ApiOperation("更新视频")
    @PutMapping
    public Result<Boolean> update(@RequestBody Video video) {
        try {
            return Result.success(videoService.updateById(video));
        } catch (Exception e) {
            e.printStackTrace();
            // 抛出异常，让全局异常处理器处理
            throw new RuntimeException("更新视频失败：" + e.getMessage());
        }
    }

    /**
     * 删除视频
     */
    @ApiOperation("删除视频")
    @DeleteMapping("/{id}")
    public Result<Boolean> delete(@PathVariable Long id) {
        try {
            return Result.success(videoService.removeById(id));
        } catch (Exception e) {
            e.printStackTrace();
            // 抛出异常，让全局异常处理器处理
            throw new RuntimeException("删除视频失败：" + e.getMessage());
        }
    }

    /**
     * 获取视频播放记录列表
     */
    @ApiOperation("获取视频播放记录列表")
    @GetMapping("/play")
    public Result<List<VideoPlay>> listPlay() {
        try {
            return Result.success(videoPlayService.list());
        } catch (Exception e) {
            e.printStackTrace();
            // 抛出异常，让全局异常处理器处理
            throw new RuntimeException("获取视频播放记录列表失败：" + e.getMessage());
        }
    }

    /**
     * 根据视频ID获取播放记录
     */
    @ApiOperation("根据视频ID获取播放记录")
    @GetMapping("/{videoId}/play")
    public Result<List<VideoPlay>> listPlayByVideoId(@PathVariable Long videoId) {
        try {
            QueryWrapper<VideoPlay> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("video_id", videoId);
            return Result.success(videoPlayService.list(queryWrapper));
        } catch (Exception e) {
            e.printStackTrace();
            // 抛出异常，让全局异常处理器处理
            throw new RuntimeException("获取视频播放记录失败：" + e.getMessage());
        }
    }

    /**
     * 新增视频播放记录
     */
    @ApiOperation("新增视频播放记录")
    @PostMapping("/play")
    public Result<Boolean> savePlay(@RequestBody VideoPlay videoPlay) {
        try {
            return Result.success(videoPlayService.save(videoPlay));
        } catch (Exception e) {
            e.printStackTrace();
            // 抛出异常，让全局异常处理器处理
            throw new RuntimeException("新增视频播放记录失败：" + e.getMessage());
        }
    }

    /**
     * 更新视频播放记录
     */
    @ApiOperation("更新视频播放记录")
    @PutMapping("/play")
    public Result<Boolean> updatePlay(@RequestBody VideoPlay videoPlay) {
        try {
            return Result.success(videoPlayService.updateById(videoPlay));
        } catch (Exception e) {
            e.printStackTrace();
            // 抛出异常，让全局异常处理器处理
            throw new RuntimeException("更新视频播放记录失败：" + e.getMessage());
        }
    }

    /**
     * 删除视频播放记录
     */
    @ApiOperation("删除视频播放记录")
    @DeleteMapping("/play/{id}")
    public Result<Boolean> deletePlay(@PathVariable Long id) {
        try {
            return Result.success(videoPlayService.removeById(id));
        } catch (Exception e) {
            e.printStackTrace();
            // 抛出异常，让全局异常处理器处理
            throw new RuntimeException("删除视频播放记录失败：" + e.getMessage());
        }
    }
}

