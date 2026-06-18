<template>
  <div class="subscriptions">
    <el-card shadow="hover">
      <div slot="header" class="card-header">
        <h3><i class="el-icon-bell"></i> 公告订阅</h3>
        <el-tag type="success" effect="plain">
          已订阅 {{ subscriptions.length }} 个分类
        </el-tag>
      </div>

      <!-- 订阅管理 -->
      <div class="subscription-section">
        <h4><i class="el-icon-folder-opened"></i> 分类订阅</h4>
        <p class="section-desc">订阅感兴趣的分类，有新公告时会自动通知您</p>
        
        <div v-if="categories.length === 0" class="loading-tip">
          <i class="el-icon-loading"></i> 加载中...
        </div>
        
        <div v-else class="category-list">
          <div 
            v-for="category in categories" 
            :key="category.id"
            class="category-item"
            :class="{ 'subscribed': isSubscribed(category.id) }"
          >
            <div class="category-info">
              <i :class="getCategoryIcon(category.id)" class="category-icon"></i>
              <div class="category-details">
                <h5>{{ category.categoryName || category.name }}</h5>
                <p>{{ category.description || '暂无描述' }}</p>
              </div>
            </div>
            <el-switch
              v-model="category.subscribed"
              active-color="#009589"
              inactive-color="#333333"
              @change="toggleSubscription(category)"
            >
            </el-switch>
          </div>
        </div>
      </div>

      <el-divider></el-divider>

      <!-- 关键词订阅（可选功能） -->
      <div class="keyword-section">
        <h4><i class="el-icon-search"></i> 关键词订阅</h4>
        <p class="section-desc">订阅特定关键词，包含这些词的公告会通知您</p>
        
        <div class="keyword-input">
          <el-input
            v-model="newKeyword"
            placeholder="输入关键词，按回车添加"
            maxlength="20"
            show-word-limit
            @keyup.enter.native="addKeyword"
          >
            <el-button 
              slot="append" 
              icon="el-icon-plus"
              @click="addKeyword"
            >
              添加
            </el-button>
          </el-input>
        </div>
        
        <div v-if="keywords.length > 0" class="keyword-tags">
          <el-tag
            v-for="(keyword, index) in keywords"
            :key="index"
            closable
            @close="removeKeyword(index)"
            style="margin: 5px;"
          >
            {{ keyword }}
          </el-tag>
        </div>
        
        <el-empty 
          v-else 
          description="暂无关键词订阅"
          :image-size="80"
        ></el-empty>
      </div>

      <el-divider></el-divider>

      <!-- 通知设置 -->
      <div class="notification-settings">
        <h4><i class="el-icon-setting"></i> 通知设置</h4>
        
        <el-form label-width="120px" size="small">
          <el-form-item label="桌面通知">
            <el-switch v-model="settings.desktopNotify"></el-switch>
            <span class="form-tip">在浏览器中显示通知</span>
          </el-form-item>
          
          <el-form-item label="声音提醒">
            <el-switch v-model="settings.soundNotify"></el-switch>
            <span class="form-tip">新公告到达时播放提示音</span>
          </el-form-item>
          
          <el-form-item label="邮件通知">
            <el-switch v-model="settings.emailNotify" disabled></el-switch>
            <span class="form-tip">发送邮件到注册邮箱（开发中）</span>
          </el-form-item>
        </el-form>
      </div>

      <!-- 提示信息 -->
      <el-alert
        title="温馨提示"
        type="info"
        :closable="false"
        show-icon
        style="margin-top: 20px;"
      >
        <p>• 订阅后，相关分类发布新公告时会收到通知</p>
        <p>• 您可以在消息中心查看订阅相关的通知</p>
        <p>• 随时可以取消订阅或修改通知设置</p>
      </el-alert>
    </el-card>
  </div>
</template>

<script>
import { getCategories } from '@/api/category'

export default {
  name: 'Subscriptions',
  data() {
    return {
      categories: [],
      keywords: [],
      newKeyword: '',
      settings: {
        desktopNotify: true,
        soundNotify: false,
        emailNotify: false
      }
    }
  },
  computed: {
    subscriptions() {
      return this.categories.filter(c => c.subscribed)
    }
  },
  created() {
    this.loadCategories()
    this.loadKeywords()
    this.loadSettings()
  },
  methods: {
    // 加载分类列表
    async loadCategories() {
      try {
        const res = await getCategories()
        this.categories = res.data.map(cat => ({
          ...cat,
          subscribed: this.isSubscribed(cat.id)
        }))
      } catch (error) {
        console.error('加载分类失败:', error)
        this.$message.error('加载分类失败')
      }
    },
    
    // 检查是否已订阅
    isSubscribed(categoryId) {
      const currentUser = localStorage.getItem('currentUser')
      if (!currentUser) return false
      
      const subscriptions = JSON.parse(localStorage.getItem(`subscriptions_${currentUser}`) || '[]')
      return subscriptions.includes(categoryId)
    },
    
    // 切换订阅状态
    toggleSubscription(category) {
      const currentUser = localStorage.getItem('currentUser')
      if (!currentUser) {
        this.$message.warning('请先登录')
        return
      }
      
      let subscriptions = JSON.parse(localStorage.getItem(`subscriptions_${currentUser}`) || '[]')
      
      if (category.subscribed) {
        // 添加订阅
        if (!subscriptions.includes(category.id)) {
          subscriptions.push(category.id)
          this.$message.success(`已订阅"${category.categoryName || category.name}"分类`)

          // 发送测试通知
          this.sendTestNotification(category.categoryName || category.name)
        }
      } else {
        // 取消订阅
        const index = subscriptions.indexOf(category.id)
        if (index !== -1) {
          subscriptions.splice(index, 1)
          this.$message.info(`已取消订阅"${category.categoryName || category.name}"分类`)
        }
      }
      
      localStorage.setItem(`subscriptions_${currentUser}`, JSON.stringify(subscriptions))
    },
    
    // 加载关键词
    loadKeywords() {
      const currentUser = localStorage.getItem('currentUser')
      if (!currentUser) return
      
      this.keywords = JSON.parse(localStorage.getItem(`keywords_${currentUser}`) || '[]')
    },
    
    // 添加关键词
    addKeyword() {
      const keyword = this.newKeyword.trim()
      if (!keyword) {
        this.$message.warning('请输入关键词')
        return
      }
      
      if (this.keywords.includes(keyword)) {
        this.$message.warning('该关键词已存在')
        this.newKeyword = ''
        return
      }
      
      this.keywords.push(keyword)
      this.saveKeywords()
      this.$message.success(`已添加关键词"${keyword}"`)
      this.newKeyword = ''
    },
    
    // 移除关键词
    removeKeyword(index) {
      this.keywords.splice(index, 1)
      this.saveKeywords()
      this.$message.success('已删除关键词')
    },
    
    // 保存关键词
    saveKeywords() {
      const currentUser = localStorage.getItem('currentUser')
      if (currentUser) {
        localStorage.setItem(`keywords_${currentUser}`, JSON.stringify(this.keywords))
      }
    },
    
    // 加载设置
    loadSettings() {
      const currentUser = localStorage.getItem('currentUser')
      if (!currentUser) return
      
      const savedSettings = JSON.parse(localStorage.getItem(`notifySettings_${currentUser}`) || '{}')
      this.settings = { ...this.settings, ...savedSettings }
    },
    
    // 保存设置
    saveSettings() {
      const currentUser = localStorage.getItem('currentUser')
      if (currentUser) {
        localStorage.setItem(`notifySettings_${currentUser}`, JSON.stringify(this.settings))
      }
    },
    
    // 获取分类图标
    getCategoryIcon(id) {
      const icons = {
        1: 'el-icon-bell',
        2: 'el-icon-document',
        3: 'el-icon-camera',
        4: 'el-icon-suitcase',
        5: 'el-icon-warning-outline'
      }
      return icons[id] || 'el-icon-document'
    },
    
    // 发送测试通知
    sendTestNotification(categoryName) {
      // 请求桌面通知权限
      if (this.settings.desktopNotify && 'Notification' in window) {
        Notification.requestPermission().then(permission => {
          if (permission === 'granted') {
            new Notification('订阅成功', {
              body: `您已订阅"${categoryName}"分类，有新公告时会通知您`,
              icon: '/favicon.ico'
            })
          }
        })
      }
    }
  },
  watch: {
    settings: {
      handler() {
        this.saveSettings()
      },
      deep: true
    }
  }
}
</script>

<style scoped>
.subscriptions {
  padding: 20px;
}
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.card-header h3 {
  margin: 0;
  font-size: 20px;
  color: var(--at-text-primary);
  display: flex;
  align-items: center;
  gap: 8px;
}
.card-header h3 i {
  color: var(--at-primary);
}
.subscription-section,
.keyword-section,
.notification-settings {
  margin-bottom: 30px;
}
h4 {
  margin: 0 0 10px 0;
  font-size: 16px;
  color: var(--at-text-primary);
  display: flex;
  align-items: center;
  gap: 8px;
}
h4 i {
  color: var(--at-primary);
}
.section-desc {
  margin: 0 0 15px 0;
  font-size: 13px;
  color: var(--at-text-tertiary);
}
.loading-tip {
  text-align: center;
  padding: 20px;
  color: var(--at-text-tertiary);
}
.category-list {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: 15px;
}
.category-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 15px;
  border: 1px solid var(--at-border-subtle);
  border-radius: 8px;
  transition: all 0.3s;
  background: var(--at-bg-card);
}
.category-item:hover {
  border-color: var(--at-primary);
  box-shadow: 0 2px 12px rgba(0, 149, 137, 0.2);
}
.category-item.subscribed {
  border-color: var(--at-primary);
  background: rgba(0, 149, 137, 0.05);
}
.category-info {
  display: flex;
  align-items: center;
  gap: 12px;
  flex: 1;
  min-width: 0;
}
.category-icon {
  font-size: 24px;
  color: var(--at-primary);
  flex-shrink: 0;
}
.category-details {
  min-width: 0;
}
.category-details h5 {
  margin: 0 0 5px 0;
  font-size: 15px;
  color: var(--at-text-primary);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}
.category-details p {
  margin: 0;
  font-size: 12px;
  color: var(--at-text-tertiary);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}
.keyword-input {
  margin-bottom: 15px;
}
.keyword-tags {
  margin-top: 10px;
}
.form-tip {
  font-size: 12px;
  color: var(--at-text-tertiary);
  margin-left: 10px;
}
@media (max-width: 768px) {
  .subscriptions {
    padding: 10px;
  }
  .category-list {
    grid-template-columns: 1fr;
  }
  .category-item {
    flex-direction: column;
    align-items: flex-start;
    gap: 10px;
  }
  .category-details h5,
  .category-details p {
    white-space: normal;
  }
}
</style>
