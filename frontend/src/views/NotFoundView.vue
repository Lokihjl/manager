<template>
  <div style="text-align: center; padding: 50px;">
    <h1>404</h1>
    <h2>页面未找到</h2>
    <p>您访问的页面不存在或已被删除</p>
    <button @click="goHome">返回首页</button>
  </div>
</template>

<script setup lang="ts">
import { useRouter } from 'vue-router'

const router = useRouter()

const goHome = () => {
  router.push('/')
}
</script>