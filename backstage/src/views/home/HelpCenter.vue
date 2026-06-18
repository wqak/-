<template>
  <div class="help-center-page">
    <div class="container">
      <!-- 页面标题 -->
      <div class="page-header">
        <h2 class="page-title">
          <i class="el-icon-info"></i> 帮助中心
        </h2>
        <p class="page-subtitle">快速了解系统功能和使用方法</p>
      </div>

      <!-- 搜索框 -->
      <el-card class="search-card">
        <el-input
          v-model="searchQuery"
          placeholder="搜索帮助文档..."
          prefix-icon="el-icon-search"
          clearable
          size="large"
        >
        </el-input>
      </el-card>

      <!-- 快速入门 -->
      <el-card class="section-card">
        <div slot="header" class="card-header">
          <span><i class="el-icon-connection"></i> 快速入门</span>
        </div>
        
        <div class="quick-start-grid">
          <div class="quick-start-item" @click="scrollToSection('basic')">
            <div class="icon-wrapper">
              <i class="el-icon-user-solid"></i>
            </div>
            <h4>账号注册与登录</h4>
            <p>了解如何注册账号和登录系统</p>
          </div>
          
          <div class="quick-start-item" @click="scrollToSection('browse')">
            <div class="icon-wrapper">
              <i class="el-icon-view"></i>
            </div>
            <h4>浏览公告</h4>
            <p>学习如何查看和筛选公告信息</p>
          </div>
          
          <div class="quick-start-item" @click="scrollToSection('interact')">
            <div class="icon-wrapper">
              <i class="el-icon-chat-dot-round"></i>
            </div>
            <h4>互动功能</h4>
            <p>掌握评论、收藏等互动操作</p>
          </div>
          
        </div>
      </el-card>

      <!-- 使用指南 -->
      <el-card class="section-card" id="guide">
        <div slot="header" class="card-header">
          <span><i class="el-icon-guide"></i> 使用指南</span>
        </div>

        <div class="guide-section" id="basic">
          <h3><i class="el-icon-user-solid"></i> 1. 账号注册与登录</h3>
          
          <el-collapse>
            <el-collapse-item title="如何注册账号？">
              <div class="guide-content">
                <ol>
                  <li>点击首页右上角的"注册"按钮</li>
                  <li>填写账号（8-12位数字）、姓名和密码</li>
                  <li>确认密码后点击"注册"按钮</li>
                  <li>注册成功后会自动登录并跳转到首页</li>
                </ol>
                <el-alert
                  title="温馨提示"
                  type="info"
                  :closable="false"
                  show-icon
                >
                  <ul style="margin: 5px 0; padding-left: 20px;">
                    <li>新注册用户默认为学生权限</li>
                    <li>请妥善保管您的账号和密码</li>
                    <li>一个账号只能注册一次</li>
                  </ul>
                </el-alert>
              </div>
            </el-collapse-item>

            <el-collapse-item title="如何登录系统？">
              <div class="guide-content">
                <ol>
                  <li>点击首页右上角的"登录"按钮</li>
                  <li>输入已注册的账号和密码</li>
                  <li>点击"登录"按钮</li>
                  <li>登录成功后会根据权限跳转到相应页面</li>
                </ol>
              </div>
            </el-collapse-item>

            <el-collapse-item title="游客模式是什么？">
              <div class="guide-content">
                <p>游客模式允许您在不登录的情况下浏览公告内容，但以下功能将无法使用：</p>
                <ul>
                  <li>发表评论</li>
                  <li>收藏公告</li>
                  <li>查看个人中心</li>
                  <li>接收消息通知</li>
                </ul>
                <p>如需使用完整功能，请先注册并登录账号。</p>
              </div>
            </el-collapse-item>
          </el-collapse>
        </div>

        <el-divider></el-divider>

        <div class="guide-section" id="browse">
          <h3><i class="el-icon-view"></i> 2. 浏览公告</h3>
          
          <el-collapse>
            <el-collapse-item title="如何查看公告列表？">
              <div class="guide-content">
                <p>您可以通过以下方式查看公告：</p>
                <ul>
                  <li>点击导航栏的"公告列表"进入完整列表页</li>
                  <li>在首页查看最新公告和热门公告</li>
                  <li>通过分类快捷入口查看特定分类的公告</li>
                </ul>
              </div>
            </el-collapse-item>

            <el-collapse-item title="如何搜索公告？">
              <div class="guide-content">
                <ol>
                  <li>在公告列表页面的搜索框中输入关键词</li>
                  <li>可以选择按分类进行筛选</li>
                  <li>点击"搜索"按钮或按回车键执行搜索</li>
                  <li>点击"重置"按钮清除所有筛选条件</li>
                </ol>
              </div>
            </el-collapse-item>

            <el-collapse-item title="如何查看公告详情？">
              <div class="guide-content">
                <p>在公告列表中点击任意公告卡片即可进入详情页，您将看到：</p>
                <ul>
                  <li>完整的公告内容</li>
                  <li>发布时间、分类、浏览量等信息</li>
                  <li>评论区，可以查看和发表评论</li>
                  <li>相关公告推荐</li>
                  <li>分享和收藏功能</li>
                </ul>
              </div>
            </el-collapse-item>
          </el-collapse>
        </div>

        <el-divider></el-divider>

        <div class="guide-section" id="interact">
          <h3><i class="el-icon-chat-dot-round"></i> 3. 互动功能</h3>
          
          <el-collapse>
            <el-collapse-item title="如何发表评论？">
              <div class="guide-content">
                <ol>
                  <li>首先确保已登录账号</li>
                  <li>进入公告详情页面</li>
                  <li>滚动到页面底部的评论区</li>
                  <li>在文本框中输入评论内容（至少5个字符）</li>
                  <li>点击"发表评论"按钮</li>
                </ol>
                <el-alert
                  title="评论规范"
                  type="warning"
                  :closable="false"
                  show-icon
                >
                  <ul style="margin: 5px 0; padding-left: 20px;">
                    <li>请文明发言，遵守社区规范</li>
                    <li>不得发布违法、违规内容</li>
                    <li>管理员有权删除不当评论</li>
                  </ul>
                </el-alert>
              </div>
            </el-collapse-item>

            <el-collapse-item title="如何收藏公告？">
              <div class="guide-content">
                <ol>
                  <li>进入公告详情页面</li>
                  <li>点击页面底部的"收藏"按钮</li>
                  <li>收藏成功后按钮会变为"已收藏"</li>
                  <li>再次点击可以取消收藏</li>
                </ol>
                <p>您可以在个人中心的"我的收藏"中查看所有收藏的公告。</p>
              </div>
            </el-collapse-item>

            <el-collapse-item title="如何查看我的评论？">
              <div class="guide-content">
                <ol>
                  <li>登录后点击顶部导航栏的用户头像</li>
                  <li>在下拉菜单中选择"个人中心"</li>
                  <li>在左侧菜单中点击"我的评论"</li>
                  <li>即可查看您发表的所有评论历史</li>
                </ol>
              </div>
            </el-collapse-item>
          </el-collapse>
        </div>

        <el-divider></el-divider>

        
      </el-card>

      <!-- 常见问题 -->
      <el-card class="section-card">
        <div slot="header" class="card-header">
          <span><i class="el-icon-question"></i> 常见问题</span>
        </div>

        <el-collapse>
          <el-collapse-item title="忘记密码怎么办？">
            <p>目前系统暂不支持在线密码找回功能。如忘记密码，请联系系统管理员重置密码。</p>
          </el-collapse-item>
          
          <el-collapse-item title="如何修改个人信息？">
            <p>登录后点击右上角用户头像，选择"个人中心"，在个人中心页面中可以修改密码和上传头像。</p>
          </el-collapse-item>
          
          <el-collapse-item title="为什么看不到某些公告？">
            <p>可能的原因：</p>
            <ul>
              <li>公告已被下架或删除</li>
              <li>公告仍处于草稿状态，未正式发布</li>
              <li>使用了搜索或筛选功能，结果不包含该公告</li>
            </ul>
          </el-collapse-item>
          
          <el-collapse-item title="如何反馈意见或报告问题？">
            <p>您可以：</p>
            <ul>
              <li>点击导航栏的"意见反馈"提交反馈</li>
              <li>在个人中心页面找到"意见反馈"入口</li>
              <li>直接联系系统管理员</li>
            </ul>
          </el-collapse-item>
          
          <el-collapse-item title="系统支持哪些浏览器？">
            <p>系统支持主流现代浏览器，包括：</p>
            <ul>
              <li>Google Chrome（推荐）</li>
              <li>Mozilla Firefox</li>
              <li>Microsoft Edge</li>
              <li>Safari</li>
            </ul>
            <p>建议使用最新版本的浏览器以获得最佳体验。</p>
          </el-collapse-item>
        </el-collapse>
      </el-card>

      <!-- 联系我们 -->
      <el-card class="section-card contact-card">
        <div slot="header" class="card-header">
          <span><i class="el-icon-phone"></i> 联系我们</span>
        </div>
        
        <div class="contact-info">
          <div class="contact-item">
            <i class="el-icon-message"></i>
            <div>
              <h4>邮箱</h4>
              <p>support@campus-notice.edu.cn</p>
            </div>
          </div>
          
          <div class="contact-item">
            <i class="el-icon-phone-outline"></i>
            <div>
              <h4>电话</h4>
              <p>010-12345678</p>
            </div>
          </div>
          
          <div class="contact-item">
            <i class="el-icon-office-building"></i>
            <div>
              <h4>地址</h4>
              <p>校园信息中心大楼 3楼</p>
            </div>
          </div>
          
          <div class="contact-item">
            <i class="el-icon-time"></i>
            <div>
              <h4>工作时间</h4>
              <p>周一至周五 9:00 - 17:00</p>
            </div>
          </div>
        </div>
      </el-card>
    </div>
  </div>
</template>

<script>
export default {
  name: 'HelpCenter',
  data() {
    return {
      searchQuery: ''
    }
  },
  methods: {
    scrollToSection(id) {
      const element = document.getElementById(id)
      if (element) {
        element.scrollIntoView({ behavior: 'smooth', block: 'start' })
      }
    }
  }
}
</script>

<style scoped>
.help-center-page {
  padding: 40px 20px;
  min-height: calc(100vh - 70px);
  background: var(--at-bg-primary);
}
.container {
  max-width: 1200px;
  margin: 0 auto;
}
.page-header {
  text-align: center;
  margin-bottom: 30px;
  position: relative;
  padding-bottom: 20px;
}
.page-header::after {
  content: '';
  position: absolute;
  bottom: 0;
  left: 50%;
  transform: translateX(-50%);
  width: 60px;
  height: 3px;
  background: var(--at-gradient-primary);
  border-radius: 2px;
}
.page-title {
  font-size: 32px;
  color: var(--at-text-primary);
  margin-bottom: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12px;
}
.page-title i {
  color: var(--at-primary);
}
.page-subtitle {
  color: var(--at-text-tertiary);
  font-size: 15px;
}
.search-card {
  margin-bottom: 30px;
  border-radius: 12px;
}
.section-card {
  margin-bottom: 30px;
  border-radius: 12px;
  overflow: hidden;
}
.card-header {
  font-size: 18px;
  font-weight: 600;
  display: flex;
  align-items: center;
  gap: 8px;
}
.card-header span i {
  color: var(--at-primary);
}
.quick-start-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
  gap: 20px;
}
.quick-start-item {
  padding: 25px;
  background: var(--at-bg-card);
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  text-align: center;
  border: 1px solid var(--at-bg-elevated);
  position: relative;
  overflow: hidden;
}
.quick-start-item::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 4px;
  background: var(--at-gradient-primary);
  transform: scaleX(0);
  transition: transform 0.3s;
}
.quick-start-item:hover {
  transform: translateY(-5px);
  box-shadow: var(--at-shadow-dropdown);
  border-color: rgba(0, 149, 137, 0.3);
}
.quick-start-item:hover::before {
  transform: scaleX(1);
}
.icon-wrapper {
  width: 70px;
  height: 70px;
  margin: 0 auto 15px;
  background: var(--at-gradient-primary);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 4px 12px rgba(0, 149, 137, 0.3);
}
.icon-wrapper i {
  font-size: 32px;
  color: var(--at-on-primary);
}
.quick-start-item h4 {
  font-size: 18px;
  color: var(--at-text-primary);
  margin-bottom: 8px;
  font-weight: 600;
}
.quick-start-item p {
  color: var(--at-text-tertiary);
  font-size: 14px;
  margin: 0;
}
.guide-section {
  margin-bottom: 30px;
}
.guide-section h3 {
  font-size: 22px;
  color: var(--at-text-primary);
  margin-bottom: 20px;
  display: flex;
  align-items: center;
  gap: 10px;
}
.guide-section h3 i {
  color: var(--at-primary);
}
.guide-content {
  padding: 10px 0;
}
.guide-content ol,
.guide-content ul {
  padding-left: 25px;
  line-height: 2;
  color: var(--at-text-tertiary);
}
.guide-content p {
  color: var(--at-text-tertiary);
  line-height: 1.8;
  margin-bottom: 10px;
}
::v-deep .el-collapse-item__header {
  font-weight: 500;
  color: var(--at-text-primary);
  font-size: 16px;
  padding: 8px 0;
}
::v-deep .el-collapse-item__header:hover {
  color: var(--at-primary);
}
::v-deep .el-collapse-item__content {
  padding: 15px 20px;
}
.contact-card {
  background: var(--at-gradient-primary);
  color: var(--at-on-primary);
}
.contact-card .card-header {
  color: white;
}
.contact-card .card-header span i {
  color: white;
}
.contact-info {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
  gap: 20px;
}
.contact-item {
  display: flex;
  align-items: center;
  gap: 15px;
  padding: 20px;
  background: rgba(255, 255, 255, 0.1);
  border-radius: 10px;
  backdrop-filter: blur(10px);
  transition: all 0.3s;
}
.contact-item:hover {
  background: rgba(255, 255, 255, 0.2);
  transform: translateY(-2px);
}
.contact-item i {
  font-size: 32px;
  opacity: 0.9;
}
.contact-item h4 {
  margin: 0 0 5px 0;
  font-size: 16px;
  font-weight: 600;
}
.contact-item p {
  margin: 0;
  opacity: 0.9;
  font-size: 14px;
}
@media (max-width: 768px) {
  .quick-start-grid {
    grid-template-columns: 1fr;
  }
  .contact-info {
    grid-template-columns: 1fr;
  }
  .guide-section h3 {
    font-size: 18px;
  }
}
</style>
