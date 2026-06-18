<template>
  <div id="app">
    <router-view/>
  </div>
</template>

<script>
import { useAuthStore } from '@/stores/auth'

export default {
  name: 'App',
  mounted() {
    // 监听来自其他标签页的 storage 事件，实现多窗口登出同步
    window.addEventListener('storage', this.handleStorageEvent)
  },
  beforeDestroy() {
    window.removeEventListener('storage', this.handleStorageEvent)
  },
  methods: {
    handleStorageEvent(event) {
      // 检测其他标签页触发的登出事件
      if (event.key === 'logout-event') {
        const authStore = useAuthStore()
        if (authStore.token) {
          authStore.logout()
          // 强制跳转到登录页
          window.location.href = '/login'
        }
      }
    }
  }
}
</script>

<style>
/* App.vue specific styles (if any) go here */
</style>
