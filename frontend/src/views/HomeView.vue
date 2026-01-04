<template>
  <div class="dashboard">
    <h2>系统看板</h2>
    
    <!-- 统计卡片 -->
    <div class="stats-grid">
      <div class="stat-card">
        <div class="stat-content">
          <div class="stat-number">{{ stats.userCount }}</div>
          <div class="stat-label">用户总数</div>
        </div>
        <div class="stat-icon user-icon">U</div>
      </div>
      <div class="stat-card">
        <div class="stat-content">
          <div class="stat-number">{{ stats.roleCount }}</div>
          <div class="stat-label">角色数量</div>
        </div>
        <div class="stat-icon role-icon">R</div>
      </div>
      <div class="stat-card">
        <div class="stat-content">
          <div class="stat-number">{{ stats.menuCount }}</div>
          <div class="stat-label">菜单数量</div>
        </div>
        <div class="stat-icon menu-icon">M</div>
      </div>
      <div class="stat-card">
        <div class="stat-content">
          <div class="stat-number">{{ stats.permissionCount }}</div>
          <div class="stat-label">权限数量</div>
        </div>
        <div class="stat-icon permission-icon">P</div>
      </div>
    </div>
    
    <!-- 简单图表 -->
    <div class="chart-section">
      <h3>用户增长趋势</h3>
      <div class="simple-chart" v-if="growthData.months && growthData.counts">
        <div 
          v-for="(month, index) in growthData.months" 
          :key="month" 
          class="chart-item"
        >
          <div 
            class="chart-bar" 
            :style="{ height: getBarHeight(index) + '%' }"
          ></div>
          <div class="chart-label">{{ getMonthLabel(month) }}</div>
        </div>
      </div>
      <div class="chart-empty" v-else>
        暂无用户增长数据
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue';
import request from '../utils/request';

// 统计数据
const stats = ref({
  userCount: 0,
  roleCount: 0,
  menuCount: 0,
  permissionCount: 0
});

// 用户增长趋势数据
const growthData = ref({
  months: [],
  counts: []
});

// 获取统计数据
const getStats = async () => {
  try {
    // 调用后端API获取统计数据，使用request工具函数自动添加token
    const data = await request({
      url: '/api/dashboard/stats',
      method: 'get'
    });
    stats.value = data;
  } catch (error) {
    console.error('获取统计数据失败:', error);
  }
};

// 获取用户增长趋势数据
const getUserGrowth = async () => {
  try {
    // 调用后端API获取用户增长趋势数据，使用request工具函数自动添加token
    const data = await request({
      url: '/api/dashboard/user-growth',
      method: 'get'
    });
    growthData.value = data;
  } catch (error) {
    console.error('获取用户增长趋势数据失败:', error);
  }
};

// 获取柱状图高度
const getBarHeight = (index) => {
  if (!growthData.value.counts || growthData.value.counts.length === 0) {
    return 0;
  }
  
  const counts = [...growthData.value.counts];
  const maxCount = Math.max(...counts);
  if (maxCount === 0) {
    return 0;
  }
  
  const count = counts[index];
  return (count / maxCount) * 100;
};

// 获取月份标签
const getMonthLabel = (month) => {
  // 将英文月份转换为中文月份
  const monthMap = {
    'JANUARY': '1月',
    'FEBRUARY': '2月',
    'MARCH': '3月',
    'APRIL': '4月',
    'MAY': '5月',
    'JUNE': '6月',
    'JULY': '7月',
    'AUGUST': '8月',
    'SEPTEMBER': '9月',
    'OCTOBER': '10月',
    'NOVEMBER': '11月',
    'DECEMBER': '12月'
  };
  return monthMap[month] || month;
};

// 组件挂载时获取数据
onMounted(async () => {
  await Promise.all([getStats(), getUserGrowth()]);
});
</script>

<style scoped>
.dashboard {
  padding: 20px;
  background-color: #f5f7fa;
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 20px;
  margin-bottom: 30px;
}

.stat-card {
  background: white;
  border-radius: 8px;
  padding: 20px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.stat-content {
  flex: 1;
}

.stat-number {
  font-size: 24px;
  font-weight: bold;
  color: #333;
  margin-bottom: 5px;
}

.stat-label {
  font-size: 14px;
  color: #666;
}

.stat-icon {
  width: 48px;
  height: 48px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
  font-weight: bold;
  color: white;
}

.user-icon {
  background: linear-gradient(135deg, #667eea, #764ba2);
}

.role-icon {
  background: linear-gradient(135deg, #67c23a, #85ce61);
}

.menu-icon {
  background: linear-gradient(135deg, #e6a23c, #ebb563);
}

.permission-icon {
  background: linear-gradient(135deg, #f56c6c, #f78989);
}

.chart-section {
  background: white;
  border-radius: 8px;
  padding: 20px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
}

.chart-section h3 {
  margin-top: 0;
  margin-bottom: 20px;
  font-size: 18px;
  color: #333;
}

.simple-chart {
  height: 200px;
  display: flex;
  align-items: flex-end;
  justify-content: space-around;
  background: #fafafa;
  border-radius: 8px;
  padding: 20px;
}

.chart-item {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  margin: 0 10px;
}

.chart-bar {
  width: 100%;
  background: linear-gradient(135deg, #667eea, #764ba2);
  border-radius: 4px 4px 0 0;
  transition: all 0.3s ease;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.chart-item:hover .chart-bar {
  transform: scaleY(1.05);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.chart-label {
  margin-top: 10px;
  font-size: 12px;
  color: #666;
}

.chart-empty {
  height: 200px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #fafafa;
  border-radius: 8px;
  color: #999;
  font-size: 14px;
}
</style>