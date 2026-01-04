<template>
  <div class="video-management">
    <h2>视频管理</h2>
    
    <!-- 视频操作区 -->
    <div class="table-card">
      <div class="table-header">
        <h3>视频列表</h3>
        <button @click="openDetailDrawer()" class="btn btn-primary">添加视频</button>
      </div>
      
      <!-- 视频表格 -->
      <div class="table-container">
        <table class="data-table">
          <thead>
            <tr>
              <th>ID</th>
              <th>视频地址</th>
              <th>展馆客户端ID</th>
              <th>删除状态</th>
              <th>操作</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="video in videos" :key="video.id">
              <td>{{ video.id }}</td>
              <td class="path-column">{{ video.videoUrl }}</td>
              <td>{{ video.stadiumCid }}</td>
              <td>
                <span :class="video.del === 0 ? 'status-active' : 'status-deleted'">
                  {{ video.del === 0 ? '未删除' : '已删除' }}
                </span>
              </td>
              <td>
                <div class="video-actions">
                  <button @click="playVideo(video)" class="btn btn-play" :disabled="video.del === 1">播放</button>
                  <button @click="editVideo(video)" class="btn btn-edit" :disabled="video.del === 1">编辑</button>
                  <button v-if="video.del === 0" @click="video.id && handleDeleteVideo(video.id)" class="btn btn-delete">删除</button>
                  <button v-else @click="video.id && handleRestoreVideo(video.id)" class="btn btn-restore">恢复</button>
                  <button @click="video.id && viewVideoPlays(video.id)" class="btn btn-view" :disabled="video.del === 1">查看播放记录</button>
                </div>
              </td>
            </tr>
          </tbody>
        </table>
        
        <!-- 空状态 -->
        <div v-if="videos.length === 0" class="empty-state">
          <span>暂无视频数据</span>
        </div>
      </div>
      
      <!-- 分页 -->
      <div v-if="total > 0" class="pagination">
        <div class="pagination-info">
          共 {{ total }} 条记录，当前第 {{ currentPage }}/{{ totalPages }} 页
        </div>
        <div class="pagination-controls">
          <button @click="changePage(1)" :disabled="currentPage === 1" class="btn btn-pagination">首页</button>
          <button @click="changePage(currentPage - 1)" :disabled="currentPage === 1" class="btn btn-pagination">上一页</button>
          <div class="page-input">
            <input type="number" v-model.number="pageInput" :min="1" :max="totalPages" @change="goToPage" class="page-input-field" />
          </div>
          <button @click="changePage(currentPage + 1)" :disabled="currentPage === totalPages" class="btn btn-pagination">下一页</button>
          <button @click="changePage(totalPages)" :disabled="currentPage === totalPages" class="btn btn-pagination">末页</button>
          <div class="page-size-selector">
            <label>每页条数：</label>
            <select v-model.number="pageSize" @change="handlePageSizeChange" class="page-size-select">
              <option value="10">10</option>
              <option value="20">20</option>
              <option value="50">50</option>
              <option value="100">100</option>
            </select>
          </div>
        </div>
      </div>
    </div>
    
    <!-- 视频播放记录弹窗 -->
    <div v-if="videoPlayRecordModalVisible" class="modal-overlay" @click.self="closeVideoPlayModal">
      <div class="modal">
        <div class="modal-header">
          <h3>视频播放记录 - {{ currentVideoTitle }}</h3>
          <button @click="closeVideoPlayModal" class="modal-close">×</button>
        </div>
        <div class="modal-body play-records-body">
          <table class="data-table play-table">
            <thead>
              <tr>
                <th style="width: 80px;">ID</th>
                <th style="width: 70px;">索引</th>
                <th style="width: 120px;">标题</th>
                <th style="width: 160px;">播放时间</th>
                <th style="width: 220px;">视频地址</th>
                <th style="width: 300px;">播放命令</th>
                <th style="width: 100px;">删除状态</th>
                <th style="width: 150px;">操作</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="play in videoPlays" :key="play.id">
                <td class="ellipsis-tooltip" :title="play.id">{{ play.id }}</td>
                <td>{{ play.index }}</td>
                <td class="ellipsis-tooltip" :title="play.title">{{ play.title }}</td>
                <td class="ellipsis-tooltip" :title="play.playTime">{{ play.playTime }}</td>
                <td class="ellipsis-tooltip" :title="play.minioUrl">{{ play.minioUrl }}</td>
                <td class="ellipsis-tooltip" :title="play.command">{{ play.command }}</td>
                <td>
                  <span :class="play.del === 0 ? 'status-active' : 'status-deleted'">
                    {{ play.del === 0 ? '未删除' : '已删除' }}
                  </span>
                </td>
                <td>
                  <div class="video-actions">
                    <button @click="editVideoPlay(play)" class="btn btn-edit">编辑</button>
                    <button @click="play.id && handleDeleteVideoPlay(play.id)" class="btn btn-delete">删除</button>
                  </div>
                </td>
              </tr>
            </tbody>
          </table>
          
          <!-- 空状态 -->
          <div v-if="videoPlays.length === 0" class="empty-state">
            <span>暂无播放记录</span>
          </div>
        </div>
        <div class="modal-footer">
          <button @click="openVideoPlayDrawer()" class="btn btn-primary">添加播放记录</button>
          <button @click="closeVideoPlayModal" class="btn btn-secondary">关闭</button>
        </div>
      </div>
    </div>
    
    <!-- 视频详情抽屉 -->
    <div v-if="detailDrawerVisible" class="drawer-overlay" @click.self="closeDetailDrawer">
      <div class="detail-drawer">
        <div class="drawer-header">
          <h3>{{ submitText }}</h3>
          <button @click="closeDetailDrawer" class="drawer-close">×</button>
        </div>
        <div class="drawer-body">
          <form class="detail-form">
            <div class="form-row">
              <div class="form-group">
                <label for="videoUrl">视频地址</label>
                <input type="text" v-model="form.videoUrl" id="videoUrl" placeholder="请输入视频在线地址" required>
              </div>
            </div>
            <div class="form-row">
              <div class="form-group">
                <label for="stadiumCid">展馆客户端ID</label>
                <input type="text" v-model="form.stadiumCid" id="stadiumCid" placeholder="请输入展馆客户端ID">
              </div>
            </div>
            <div class="form-row">
              <div class="form-group">
                <label for="del">删除状态</label>
                <select v-model.number="form.del" id="del">
                  <option value="0">未删除</option>
                  <option value="1">已删除</option>
                </select>
              </div>
            </div>
          </form>
        </div>
        <div class="drawer-footer">
          <button @click="closeDetailDrawer" class="btn btn-secondary">取消</button>
          <button @click="handleSubmit" class="btn btn-primary">{{ submitText }}</button>
        </div>
      </div>
    </div>
    
    <!-- 视频播放记录详情抽屉 -->
    <div v-if="videoPlayDrawerVisible" class="drawer-overlay" @click.self="closeVideoPlayDrawer">
      <div class="detail-drawer">
        <div class="drawer-header">
          <h3>{{ videoPlaySubmitText }}</h3>
          <button @click="closeVideoPlayDrawer" class="drawer-close">×</button>
        </div>
        <div class="drawer-body">
          <form class="detail-form">

            <div class="form-row">
              <div class="form-group">
                <label for="playIndex">索引</label>
                <input type="number" v-model.number="videoPlayForm.index" id="playIndex" placeholder="请输入索引">
              </div>
            </div>
            <div class="form-row">
              <div class="form-group">
                <label for="playTitle">标题 <span class="required">*</span></label>
                <input type="text" v-model="videoPlayForm.title" id="playTitle" placeholder="请输入视频标题">
              </div>
            </div>
            <div class="form-row">
              <div class="form-group">
                <label for="playTime">播放时间 <span class="required">*</span></label>
                <input type="datetime-local" v-model="videoPlayForm.playTime" id="playTime" class="datetime-input">
              </div>
            </div>
            <div class="form-row">
              <div class="form-group">
                <label for="playMinioUrl">视频地址 <span class="required">*</span></label>
                <input type="text" v-model="videoPlayForm.minioUrl" id="playMinioUrl" placeholder="请输入视频地址">
              </div>
            </div>
            <div class="form-row">
              <div class="form-group">
                <label for="playCommand">播放命令 <span class="required">*</span></label>
                <textarea v-model="videoPlayForm.command" id="playCommand" placeholder="请输入播放命令" rows="5" class="textarea-input"></textarea>
              </div>
            </div>
            <div class="form-row">
              <div class="form-group">
                <label for="playDel">删除状态</label>
                <select v-model.number="videoPlayForm.del" id="playDel">
                  <option value="0">未删除</option>
                  <option value="1">已删除</option>
                </select>
              </div>
            </div>
          </form>
        </div>
        <div class="drawer-footer">
          <button @click="closeVideoPlayDrawer" class="btn btn-secondary">取消</button>
          <button @click="handleVideoPlaySubmit" class="btn btn-primary">{{ videoPlaySubmitText }}</button>
        </div>
      </div>
    </div>
    
    <!-- 视频播放弹窗 -->
    <div v-if="videoPlayModalVisible" class="modal-overlay" @click.self="closeVideoPlayWindow">
      <div class="modal video-modal">
        <div class="modal-header">
          <h3>视频播放 - {{ currentPlayVideoTitle }}</h3>
          <button @click="closeVideoPlayWindow" class="modal-close">×</button>
        </div>
        <div class="modal-body video-player-container">
          <video v-if="currentVideoUrl" class="video-player" controls autoplay>
            <source :src="currentVideoUrl" type="video/mp4">
            您的浏览器不支持HTML5视频播放
          </video>
          <div v-else class="empty-state">
            <span>暂无视频可播放</span>
          </div>
        </div>
        <div class="modal-footer">
          <button @click="closeVideoPlayWindow" class="btn btn-secondary">关闭</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, computed } from 'vue'
import { Video, VideoPlay, getVideoPage, getVideoById, addVideo, updateVideo, deleteVideo, getVideoPlayByVideoId, deleteVideoPlay, updateVideoPlay, addVideoPlay } from '@/api/video'

const videos = ref<Video[]>([]);
const videoPlays = ref<VideoPlay[]>([]);
const form = ref<Video>({
  title: '',
  description: '',
  videoUrl: '',
  stadiumCid: '',
  del: 0,
  videoPath: '',
  coverPath: '',
  duration: 0,
  status: 1
});
const videoPlayForm = ref<VideoPlay>({
  videoId: 0,
  index: 0,
  del: 0,
  title: '',
  playTime: '',
  minioUrl: '',
  command: ''
});
const isEdit = ref(false);
const isVideoPlayEdit = ref(false);
const editId = ref<bigint | undefined>(undefined);
const videoPlayEditId = ref<bigint | undefined>(undefined);
const detailDrawerVisible = ref(false);
const videoPlayRecordModalVisible = ref(false);
const videoPlayDrawerVisible = ref(false);
const videoPlayModalVisible = ref(false);
const currentVideoId = ref<bigint | undefined>(undefined);
const currentVideoTitle = ref('');
const currentPlayVideoTitle = ref('');
const currentVideoUrl = ref<string>('');
const videoPlaySubmitText = ref('添加');
const submitText = ref('添加');

// 排序和分页相关状态
const currentPage = ref(1);
const pageSize = ref(10);
const pageInput = ref(1);
const total = ref(0);

// 计算总页数
const totalPages = computed(() => {
  return Math.ceil(total.value / pageSize.value) || 1
})

// 获取视频列表
const getVideos = async () => {
  try {
    const response = await getVideoPage(currentPage.value, pageSize.value)
    videos.value = response.data?.records || []
    total.value = response.data?.total || 0
  } catch (error) {
    console.error('获取视频列表失败:', error)
    videos.value = []
    total.value = 0
  }
}

// 播放视频
const playVideo = (video: Video) => {
  currentVideoUrl.value = video.videoUrl || ''
  currentPlayVideoTitle.value = video.title || ''
  videoPlayModalVisible.value = true
}

// 打开详情抽屉
const openDetailDrawer = () => {
  form.value = {
    videoUrl: '',
    stadiumCid: '',
    del: 0
  }
  isEdit.value = false
  submitText.value = '添加'
  detailDrawerVisible.value = true
}

// 恢复视频（逻辑恢复）
const handleRestoreVideo = async (id: number) => {
  if (confirm('确定要恢复这个视频吗？')) {
    try {
      await updateVideo({ id, del: 0 })
      getVideos()
    } catch (error) {
      console.error('恢复视频失败:', error)
    }
  }
}

// 打开视频播放记录抽屉
const openVideoPlayDrawer = () => {
  // 计算最大索引值
  let maxIndex = 0
  if (videoPlays.value && videoPlays.value.length > 0) {
    maxIndex = Math.max(...videoPlays.value.map(play => play.index || 0))
  }
  
  videoPlayForm.value = {
    videoId: currentVideoId.value || BigInt(0),
    index: maxIndex + 1,
    del: 0,
    title: '',
    playTime: '',
    minioUrl: '',
    command: ''
  }
  isVideoPlayEdit.value = false
  videoPlaySubmitText.value = '添加'
  videoPlayDrawerVisible.value = true
}

// 关闭视频播放记录抽屉
const closeVideoPlayDrawer = () => {
  videoPlayDrawerVisible.value = false
  videoPlayForm.value = {
    videoId: 0,
    index: 0,
    del: 0,
    title: '',
    playTime: '',
    minioUrl: '',
    command: ''
  }
  isVideoPlayEdit.value = false
  videoPlayEditId.value = undefined
}

// 编辑视频播放记录
const editVideoPlay = (play: VideoPlay) => {
  // 添加日志查看play对象完整内容
  console.log('编辑前的play对象:', play);
  isVideoPlayEdit.value = true
  videoPlayEditId.value = play.id
  videoPlaySubmitText.value = '更新'
  videoPlayForm.value = { ...play }
  videoPlayDrawerVisible.value = true
}

// 提交视频播放记录表单
const handleVideoPlaySubmit = async () => {
  // 表单验证
  if (!videoPlayForm.value.title?.trim()) {
    alert('请输入视频标题')
    return
  }
  if (!videoPlayForm.value.playTime) {
    alert('请选择播放时间')
    return
  }
  if (!videoPlayForm.value.minioUrl?.trim()) {
    alert('请输入视频地址')
    return
  }
  if (!videoPlayForm.value.command?.trim()) {
    alert('请输入播放命令')
    return
  }
  
  try {
    if (isVideoPlayEdit.value && videoPlayEditId.value) {
      // 更新视频播放记录
      const response = await updateVideoPlay({ ...videoPlayForm.value, id: videoPlayEditId.value })
      // 检查响应是否为字符串，如果是则转换为对象
      if (typeof response === 'string') {
        alert(response)
      } else {
        closeVideoPlayDrawer()
        // 重新获取视频播放记录
        if (currentVideoId.value) {
          await viewVideoPlays(currentVideoId.value)
        }
      }
    } else {
      // 添加视频播放记录
      const response = await addVideoPlay(videoPlayForm.value)
      // 检查响应是否为字符串，如果是则转换为对象
      if (typeof response === 'string') {
        alert(response)
      } else {
        closeVideoPlayDrawer()
        // 重新获取视频播放记录
        if (currentVideoId.value) {
          await viewVideoPlays(currentVideoId.value)
        }
      }
    }
  } catch (error) {
    console.error('操作视频播放记录失败:', error)
    alert('操作失败，请稍后重试')
  }
}

// 删除视频播放记录（逻辑删除）
const handleDeleteVideoPlay = async (id: number) => {
  if (confirm('确定要删除这个视频播放记录吗？')) {
    try {
      await updateVideoPlay({ id, del: 1 })
      // 重新获取视频播放记录
      if (currentVideoId.value) {
        await viewVideoPlays(currentVideoId.value)
      }
    } catch (error) {
      console.error('删除视频播放记录失败:', error)
      alert('删除失败，请稍后重试')
    }
  }
}

// 关闭详情抽屉
const closeDetailDrawer = () => {
  detailDrawerVisible.value = false
}

// 编辑视频
const editVideo = async (video: Video) => {
  isEdit.value = true
  editId.value = video.id
  submitText.value = '更新'
  form.value = { ...video }
  detailDrawerVisible.value = true
}

// 处理表单提交
const handleSubmit = async () => {
  try {
    if (isEdit.value && editId.value) {
      await updateVideo({ ...form.value, id: editId.value })
    } else {
      await addVideo(form.value)
    }
    closeDetailDrawer()
    getVideos()
  } catch (error) {
    console.error('操作视频失败:', error)
  }
}

// 删除视频（逻辑删除）
const handleDeleteVideo = async (id: number) => {
  if (confirm('确定要删除这个视频吗？')) {
    try {
      await updateVideo({ id, del: 1 })
      getVideos()
    } catch (error) {
      console.error('删除视频失败:', error)
    }
  }
}

// 查看视频播放记录
const viewVideoPlays = async (videoId: number) => {
  try {
    currentVideoId.value = videoId
    const video = videos.value.find(v => v.id === videoId)
    currentVideoTitle.value = video?.title || ''
    const response = await getVideoPlayByVideoId(videoId)
    // 添加日志查看返回的数据
    console.log('获取的视频播放记录111:', response)
    videoPlays.value = response
    videoPlayRecordModalVisible.value = true
  } catch (error) {
    console.error('获取视频播放记录失败:', error)
    videoPlays.value = []
    videoPlayRecordModalVisible.value = true
  }
}

// 关闭播放记录弹窗
const closeVideoPlayModal = () => {
  videoPlayRecordModalVisible.value = false
  currentVideoId.value = undefined
  currentVideoTitle.value = ''
  videoPlays.value = []
}

// 关闭视频播放弹窗
const closeVideoPlayWindow = () => {
  videoPlayModalVisible.value = false
  currentVideoUrl.value = ''
  currentPlayVideoTitle.value = ''
}

// 日期格式化
const formatDate = (dateString?: string) => {
  if (!dateString) return ''
  const date = new Date(dateString)
  return date.toLocaleString('zh-CN')
}

// 页码变化
const changePage = (page: number) => {
  if (page < 1 || page > totalPages.value) return
  currentPage.value = page
  pageInput.value = page
  getVideos()
}

// 跳转到指定页码
const goToPage = () => {
  let page = pageInput.value
  if (isNaN(page) || page < 1) {
    page = 1
  } else if (page > totalPages.value) {
    page = totalPages.value
  }
  pageInput.value = page
  changePage(page)
}

// 每页条数变化
const handlePageSizeChange = () => {
  currentPage.value = 1
  pageInput.value = 1
  getVideos()
}

// 组件挂载时获取视频列表
onMounted(() => {
  getVideos()
})
</script>

<style scoped>
.video-management {
  padding: 20px;
  background-color: #f5f7fa;
  min-height: 100vh;
}

.video-management h2 {
  color: #2c3e50;
  margin-bottom: 20px;
  font-size: 24px;
  font-weight: 600;
}

.table-card {
  background: white;
  border-radius: 8px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
  margin-bottom: 20px;
  overflow: hidden;
}

.table-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px;
  border-bottom: 1px solid #e4e7ed;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
}

.table-header h3 {
  margin: 0;
  font-size: 18px;
  font-weight: 600;
}

.table-container {
  overflow-x: auto;
}

.data-table {
  width: 100%;
  border-collapse: collapse;
  background: white;
}

.data-table thead {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
}

.data-table th,
.data-table td {
  padding: 12px 15px;
  text-align: left;
  border-bottom: 1px solid #e4e7ed;
}

.data-table th {
  font-weight: 600;
  font-size: 14px;
  white-space: nowrap;
}

.data-table td {
  font-size: 14px;
}

.data-table tbody tr:hover {
  background-color: #f5f7fa;
  cursor: pointer;
}

.description-column {
  max-width: 200px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.path-column {
  max-width: 150px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.status-badge {
  padding: 4px 12px;
  border-radius: 12px;
  font-size: 12px;
  font-weight: 500;
  text-transform: uppercase;
}

.status-active {
  background: rgba(103, 194, 58, 0.2);
  color: #67c23a;
}

.status-inactive {
  background: rgba(245, 108, 108, 0.2);
  color: #f56c6c;
}

.status-deleted {
  background: rgba(144, 147, 153, 0.2);
  color: #909399;
}

/* 视频播放记录弹窗优化 */
.play-records-body {
  max-height: 400px;
  overflow-y: auto;
  overflow-x: auto;
}

.play-table {
  width: 100%;
  table-layout: fixed;
}

.modal {
  max-width: 120vw;
  max-height: 95vh;
  overflow: auto;
  width: 1400px;
}

.modal-body {
  overflow-x: auto;
}

/* 省略号和tooltip样式 */
.ellipsis-tooltip {
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  position: relative;
  cursor: help;
}

/* 统一所有需要省略的列样式 */
.path-column {
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  position: relative;
  cursor: help;
}

.video-actions {
  display: flex;
  gap: 8px;
}

.btn {
  padding: 8px 16px;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-size: 14px;
  font-weight: 500;
  transition: all 0.3s ease;
}

.btn-primary {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
}

.btn-primary:hover {
  opacity: 0.9;
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.4);
}

.btn-secondary {
  background: #f5f7fa;
  color: #909399;
  border: 1px solid #dcdfe6;
}

.btn-secondary:hover {
  background: #e4e7ed;
}

.btn-edit {
  background: #ecf5ff;
  color: #409eff;
  padding: 6px 12px;
  font-size: 12px;
}

.btn-edit:hover {
  background: #c6e2ff;
}

.btn-delete {
  background: #fef0f0;
  color: #f56c6c;
  padding: 6px 12px;
  font-size: 12px;
}

.btn-delete:hover {
  background: #fbc4c4;
}

.btn-view {
  background: #f0f9eb;
  color: #67c23a;
  padding: 6px 12px;
  font-size: 12px;
}

.btn-view:hover {
  background: #e1f3d8;
}

.btn-play {
  background: #fff3cd;
  color: #856404;
  padding: 6px 12px;
  font-size: 12px;
}

.btn-play:hover {
  background: #ffeaa7;
}

.btn-restore {
  background: #e7f5ff;
  color: #1890ff;
  padding: 6px 12px;
  font-size: 12px;
}

.btn-restore:hover {
  background: #bae0ff;
}

/* 视频播放弹窗样式 */
.video-modal {
  max-width: 1000px;
  width: 95%;
}

.video-player-container {
  display: flex;
  justify-content: center;
  align-items: center;
  padding: 20px;
}

.video-player {
  width: 100%;
  max-width: 800px;
  height: auto;
  border-radius: 8px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.empty-state {
  padding: 40px 0;
  text-align: center;
  color: #909399;
  background: white;
}

/* 美化版时间控件样式 */
.datetime-input {
  width: 100%;
  padding: 10px;
  border: 1px solid #e4e7ed;
  border-radius: 6px;
  font-size: 14px;
  transition: all 0.3s ease;
  box-sizing: border-box;
  background-color: white;
}

.datetime-input:focus {
  outline: none;
  border-color: #667eea;
  box-shadow: 0 0 0 2px rgba(102, 126, 234, 0.2);
}

/* 美化版文本区域样式 */
.textarea-input {
  width: 100%;
  padding: 10px;
  border: 1px solid #e4e7ed;
  border-radius: 6px;
  font-size: 14px;
  transition: all 0.3s ease;
  box-sizing: border-box;
  background-color: white;
  resize: vertical;
  font-family: inherit;
  line-height: 1.5;
}

.textarea-input:focus {
  outline: none;
  border-color: #667eea;
  box-shadow: 0 0 0 2px rgba(102, 126, 234, 0.2);
}

/* 只读输入框样式 */
.readonly-input {
  background-color: #f5f7fa;
  cursor: not-allowed;
  opacity: 0.8;
}

.readonly-input:focus {
  border-color: #e4e7ed;
  box-shadow: none;
}

/* 必填字段星号样式 */
.required {
  color: #f56c6c;
  margin-left: 4px;
}

/* 分页样式 */
.pagination {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px;
  background: white;
  border-top: 1px solid #e4e7ed;
}

.pagination-info {
  color: #606266;
  font-size: 14px;
}

.pagination-controls {
  display: flex;
  align-items: center;
  gap: 10px;
}

.btn-pagination {
  background: white;
  color: #606266;
  border: 1px solid #dcdfe6;
  padding: 6px 12px;
  font-size: 14px;
}

.btn-pagination:hover:not(:disabled) {
  background: #f5f7fa;
  border-color: #c6e2ff;
  color: #409eff;
}

.btn-pagination:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.page-input {
  display: flex;
  align-items: center;
  gap: 5px;
}

.page-input-field {
  width: 60px;
  padding: 6px 10px;
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  font-size: 14px;
  text-align: center;
  outline: none;
  transition: all 0.3s ease;
}

.page-input-field:focus {
  border-color: #409eff;
  box-shadow: 0 0 0 2px rgba(64, 158, 255, 0.2);
}

.page-size-selector {
  display: flex;
  align-items: center;
  gap: 5px;
}

.page-size-select {
  padding: 6px 10px;
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  font-size: 14px;
  outline: none;
  transition: all 0.3s ease;
  cursor: pointer;
}

.page-size-select:focus {
  border-color: #409eff;
  box-shadow: 0 0 0 2px rgba(64, 158, 255, 0.2);
}

/* 弹窗样式 */
.modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  justify-content: center;
  align-items: center;
  z-index: 1000;
}

.modal {
  background: white;
  border-radius: 8px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.15);
  width: 90%;
  max-width: 1400px;
  max-height: 80vh;
  overflow-y: auto;
}

.modal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px;
  border-bottom: 1px solid #e4e7ed;
}

.modal-header h3 {
  margin: 0;
  font-size: 18px;
  font-weight: 600;
  color: #303133;
}

.modal-close {
  background: none;
  border: none;
  font-size: 24px;
  cursor: pointer;
  color: #909399;
  transition: all 0.3s ease;
}

.modal-close:hover {
  color: #606266;
}

.modal-body {
  padding: 20px;
}

.modal-footer {
  display: flex;
  justify-content: flex-end;
  align-items: center;
  padding: 20px;
  border-top: 1px solid #e4e7ed;
  gap: 12px;
}

/* 抽屉样式 */
.drawer-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  justify-content: flex-end;
  z-index: 1000;
}

.detail-drawer {
  background: white;
  width: 100%;
  max-width: 500px;
  height: 100vh;
  box-shadow: -2px 0 8px rgba(0, 0, 0, 0.15);
  display: flex;
  flex-direction: column;
}

.drawer-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px;
  border-bottom: 1px solid #e4e7ed;
}

.drawer-header h3 {
  margin: 0;
  font-size: 18px;
  font-weight: 600;
  color: #303133;
}

.drawer-close {
  background: none;
  border: none;
  font-size: 24px;
  cursor: pointer;
  color: #909399;
  transition: all 0.3s ease;
}

.drawer-close:hover {
  color: #606266;
}

.drawer-body {
  padding: 20px;
  overflow-y: auto;
  flex: 1;
}

.drawer-footer {
  display: flex;
  justify-content: flex-end;
  align-items: center;
  padding: 20px;
  border-top: 1px solid #e4e7ed;
  gap: 12px;
}

/* 表单样式 */
.detail-form {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.form-row {
  display: flex;
  gap: 16px;
}

.form-group {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.form-group label {
  font-size: 14px;
  font-weight: 500;
  color: #606266;
}

.form-group input,
.form-group select,
.form-group textarea {
  padding: 10px 12px;
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  font-size: 14px;
  outline: none;
  transition: all 0.3s ease;
}

.form-group input:focus,
.form-group select:focus,
.form-group textarea:focus {
  border-color: #409eff;
  box-shadow: 0 0 0 2px rgba(64, 158, 255, 0.2);
}

.form-group textarea {
  resize: vertical;
}

/* 播放记录表格 */
.play-table {
  width: 100%;
  border-collapse: collapse;
  background: white;
}

.play-table thead {
  background: #f5f7fa;
}

.play-table th,
.play-table td {
  padding: 10px 12px;
  text-align: left;
  border-bottom: 1px solid #e4e7ed;
  font-size: 13px;
}

/* 响应式设计 */
@media (max-width: 1200px) {
  .table-container {
    overflow-x: auto;
  }
  
  .data-table {
    min-width: 1000px;
  }
}

@media (max-width: 768px) {
  .video-management {
    padding: 10px;
  }
  
  .table-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 10px;
  }
  
  .form-row {
    flex-direction: column;
  }
  
  /* 移动端分页样式 */
  .pagination {
    flex-direction: column;
    gap: 15px;
    align-items: stretch;
  }
  
  .pagination-controls {
    justify-content: center;
    flex-wrap: wrap;
  }
}
</style>
