import request from '../utils/request'

// 视频数据类型定义
export interface Video {
  id?: number
  videoUrl?: string
  stadiumCid?: string
  del?: number
}

// 视频播放记录数据类型定义
export interface VideoPlay {
  id?: string
  videoId: number
  index?: number
  del?: number
  title?: string
  playTime?: string
  minioUrl?: string
  command?: string
}

/**
 * 获取视频列表
 */
export const getVideoList = () => {
  return request({
    url: '/api/video',
    method: 'get'
  })
}

/**
 * 分页获取视频列表
 */
export const getVideoPage = (page: number, pageSize: number) => {
  return request({
    url: '/api/video/page',
    method: 'get',
    params: {
      page,
      pageSize
    }
  })
}

/**
 * 根据ID获取视频
 */
export const getVideoById = (id: number) => {
  return request({
    url: `/api/video/${id}`,
    method: 'get'
  })
}

/**
 * 新增视频
 */
export const addVideo = (data: Video) => {
  return request({
    url: '/api/video',
    method: 'post',
    data
  })
}

/**
 * 更新视频
 */
export const updateVideo = (data: Video) => {
  return request({
    url: '/api/video',
    method: 'put',
    data
  })
}

/**
 * 删除视频
 */
export const deleteVideo = (id: number) => {
  return request({
    url: `/api/video/${id}`,
    method: 'delete'
  })
}

/**
 * 获取视频播放记录列表
 */
export const getVideoPlayList = () => {
  return request({
    url: '/api/video/play',
    method: 'get'
  })
}

/**
 * 根据视频ID获取播放记录
 */
export const getVideoPlayByVideoId = (videoId: number) => {
  return request({
    url: `/api/video/${videoId}/play`,
    method: 'get'
  })
}

/**
 * 新增视频播放记录
 */
export const addVideoPlay = (data: VideoPlay) => {
  return request({
    url: '/api/video/play',
    method: 'post',
    data
  })
}

/**
 * 更新视频播放记录
 */
export const updateVideoPlay = (data: VideoPlay) => {
  return request({
    url: '/api/video/play',
    method: 'put',
    data
  })
}

/**
 * 删除视频播放记录
 */
export const deleteVideoPlay = (id: number) => {
  return request({
    url: `/api/video/play/${id}`,
    method: 'delete'
  })
}
