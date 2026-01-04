<template>
  <div class="job-container">
    <div class="job-header">
      <h2>定时管理</h2>
    </div>
    <div class="job-content">
      <!-- 主界面：显示操作指南和手动加载选项 -->
      <div v-if="!showIframe" class="job-main-container">
        <div class="job-info-card">
          <div class="info-icon">📋</div>
          <h3>XXL-JOB 定时任务管理</h3>
          <p>XXL-JOB 是一个分布式任务调度平台，用于管理和执行定时任务。</p>
          
          <div class="info-section">
            <h4>服务状态</h4>
            <div class="status-indicator">
              <span class="status-dot"></span>
              <span class="status-text">XXL-JOB Admin 服务未连接</span>
            </div>
          </div>
          
          <div class="info-section">
            <h4>配置步骤</h4>
            <div class="config-steps">
              <div class="step-item">
                <span class="step-number">1</span>
                <span class="step-text">下载 XXL-JOB Admin 安装包</span>
              </div>
              <div class="step-item">
                <span class="step-number">2</span>
                <span class="step-text">配置 MySQL 数据库连接</span>
              </div>
              <div class="step-item">
                <span class="step-number">3</span>
                <span class="step-text">启动 XXL-JOB Admin 服务</span>
              </div>
              <div class="step-item">
                <span class="step-number">4</span>
                <span class="step-text">服务地址：{{ xxlJobAdminUrl }}</span>
              </div>
            </div>
          </div>
          
          <div class="action-buttons">
            <button class="primary-btn" @click="loadIframe">
              <span class="btn-icon">🔗</span>
              连接到 XXL-JOB Admin
            </button>
            <button class="secondary-btn" @click="showHelp = !showHelp">
              <span class="btn-icon">❓</span>
              {{ showHelp ? '隐藏帮助' : '显示帮助' }}
            </button>
          </div>
          
          <!-- 帮助信息 -->
          <div v-if="showHelp" class="help-section">
            <h4>常见问题</h4>
            <div class="help-item">
              <h5>Q: 如何下载 XXL-JOB Admin？</h5>
              <p>A: 从 GitHub 仓库下载：<a href="https://github.com/xuxueli/xxl-job" target="_blank">https://github.com/xuxueli/xxl-job</a></p>
            </div>
            <div class="help-item">
              <h5>Q: 默认端口是多少？</h5>
              <p>A: 默认端口是 8080，可以在配置文件中修改。</p>
            </div>
            <div class="help-item">
              <h5>Q: 忘记密码怎么办？</h5>
              <p>A: 默认管理员账号：admin，密码：123456</p>
            </div>
          </div>
        </div>
      </div>
      
      <!-- XXL-JOB Admin iframe -->
      <div v-else class="job-iframe-wrapper">
        <div class="iframe-header">
          <h3>XXL-JOB Admin</h3>
          <div class="iframe-actions">
            <button class="back-btn" @click="showIframe = false">
              <span class="btn-icon">←</span>
              返回
            </button>
          </div>
        </div>
        <iframe 
          ref="jobIframe" 
          :src="xxlJobAdminUrl" 
          class="job-iframe"
          frameborder="0"
          scrolling="auto"
          @load="handleIframeLoad"
        ></iframe>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'

const jobIframe = ref<HTMLIFrameElement | null>(null)
const xxlJobAdminUrl = ref('http://10.10.20.151:9901/xxl-job-admin')
const showIframe = ref(false) // 默认不显示iframe
const showHelp = ref(false) // 是否显示帮助信息

// 加载iframe
const loadIframe = () => {
  // 直接设置iframe src，然后显示
  if (jobIframe.value) {
    jobIframe.value.src = xxlJobAdminUrl.value
  }
  showIframe.value = true
}

// iframe加载完成处理
const handleIframeLoad = () => {
  console.log('XXL-JOB admin 加载完成')
  // 尝试获取iframe内部URL，检查登录状态
  try {
    if (jobIframe.value?.contentWindow) {
      const iframeUrl = jobIframe.value.contentWindow.location.href
      console.log('IFrame当前URL:', iframeUrl)
      // 如果URL包含dashboard或index，说明登录成功
      if (iframeUrl.includes('/dashboard') || iframeUrl.includes('/index')) {
        console.log('XXL-JOB登录成功')
      }
    }
  } catch (e) {
    console.log('跨域访问限制，无法获取iframe内部URL')
  }
}
</script>

<style scoped>
.job-container {
  width: 100%;
  height: 100%;
  display: flex;
  flex-direction: column;
}

.job-header {
  padding: 16px;
  border-bottom: 1px solid #e8e8e8;
  background-color: #fff;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.09);
}

.job-header h2 {
  margin: 0;
  font-size: 18px;
  font-weight: 600;
  color: #333;
}

.job-content {
  flex: 1;
  overflow: hidden;
  background-color: #f0f2f5;
  padding: 20px;
}

/* 主界面样式 */
.job-main-container {
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
}

.job-info-card {
  background-color: white;
  border-radius: 12px;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.1);
  padding: 32px;
  max-width: 600px;
  width: 100%;
  text-align: center;
}

.info-icon {
  font-size: 64px;
  margin-bottom: 16px;
}

.job-info-card h3 {
  margin: 0 0 12px 0;
  color: #333;
  font-size: 24px;
  font-weight: 600;
}

.job-info-card p {
  margin: 0 0 24px 0;
  color: #666;
  font-size: 16px;
  line-height: 1.5;
}

/* 信息区块 */
.info-section {
  margin-bottom: 24px;
  text-align: left;
}

.info-section h4 {
  margin: 0 0 16px 0;
  color: #333;
  font-size: 18px;
  font-weight: 500;
  border-bottom: 1px solid #eee;
  padding-bottom: 8px;
}

/* 状态指示器 */
.status-indicator {
  display: flex;
  align-items: center;
  padding: 12px;
  background-color: #f8f9fa;
  border-radius: 6px;
  margin-bottom: 16px;
}

.status-dot {
  width: 12px;
  height: 12px;
  border-radius: 50%;
  background-color: #e74c3c;
  margin-right: 12px;
  animation: pulse 2s infinite;
}

@keyframes pulse {
  0% { opacity: 1; }
  50% { opacity: 0.5; }
  100% { opacity: 1; }
}

.status-text {
  color: #666;
  font-size: 14px;
}

/* 配置步骤 */
.config-steps {
  background-color: #f8f9fa;
  border-radius: 6px;
  padding: 16px;
}

.step-item {
  display: flex;
  align-items: center;
  margin-bottom: 12px;
  font-size: 14px;
  color: #555;
  line-height: 1.4;
}

.step-item:last-child {
  margin-bottom: 0;
}

.step-number {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 24px;
  height: 24px;
  border-radius: 50%;
  background-color: #3498db;
  color: white;
  font-weight: bold;
  margin-right: 12px;
  font-size: 12px;
  flex-shrink: 0;
}

.step-text {
  flex: 1;
}

/* 操作按钮 */
.action-buttons {
  display: flex;
  gap: 12px;
  justify-content: center;
  margin-bottom: 24px;
}

.primary-btn,
.secondary-btn {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  padding: 12px 24px;
  border: none;
  border-radius: 6px;
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.3s ease;
}

.primary-btn {
  background-color: #3498db;
  color: white;
}

.primary-btn:hover {
  background-color: #2980b9;
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(52, 152, 219, 0.3);
}

.secondary-btn {
  background-color: #f0f2f5;
  color: #666;
  border: 1px solid #ddd;
}

.secondary-btn:hover {
  background-color: #e9ecef;
  transform: translateY(-1px);
}

.btn-icon {
  font-size: 16px;
}

/* 帮助信息 */
.help-section {
  background-color: #f8f9fa;
  border-radius: 6px;
  padding: 20px;
  text-align: left;
}

.help-section h4 {
  margin: 0 0 16px 0;
  color: #333;
  font-size: 16px;
  font-weight: 500;
}

.help-item {
  margin-bottom: 16px;
}

.help-item:last-child {
  margin-bottom: 0;
}

.help-item h5 {
  margin: 0 0 8px 0;
  color: #3498db;
  font-size: 14px;
  font-weight: 500;
}

.help-item p {
  margin: 0;
  color: #666;
  font-size: 14px;
  line-height: 1.5;
}

.help-item a {
  color: #3498db;
  text-decoration: none;
}

.help-item a:hover {
  text-decoration: underline;
}

/* iframe 样式 */
.job-iframe-wrapper {
  width: 100%;
  height: 100%;
  background-color: white;
  border-radius: 8px;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.1);
  overflow: hidden;
  display: flex;
  flex-direction: column;
}

.iframe-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 12px 16px;
  background-color: #f8f9fa;
  border-bottom: 1px solid #eee;
}

.iframe-header h3 {
  margin: 0;
  color: #333;
  font-size: 16px;
  font-weight: 500;
}

.iframe-actions {
  display: flex;
  gap: 8px;
}

.back-btn {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 8px 16px;
  background-color: #fff;
  border: 1px solid #ddd;
  border-radius: 4px;
  font-size: 13px;
  color: #666;
  cursor: pointer;
  transition: all 0.2s ease;
}

.back-btn:hover {
  background-color: #f0f2f5;
  color: #333;
}

.job-iframe {
  flex: 1;
  width: 100%;
  height: 100%;
  border: none;
}
</style>