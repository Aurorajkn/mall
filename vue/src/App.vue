<template>
  <div class="app-container">
    <el-header v-if="!$route.meta.hideHeader" class="header">
      <div class="header-inner">
        <div class="logo">MALL<span>.</span></div>
        <el-menu mode="horizontal" :default-active="activeIndex" router class="nav-menu">
          <el-menu-item index="/">首页</el-menu-item>
          <el-menu-item index="/products">全部商品</el-menu-item>
          <el-menu-item index="/cart">
            <el-badge :value="cartStore.totalCount" class="cart-badge" :hidden="cartStore.totalCount === 0">
              购物车
            </el-badge>
          </el-menu-item>
        </el-menu>
        <div class="user-actions">
          <el-input v-model="keyword" placeholder="搜索商品..." prefix-icon="Search" class="search-input" @input="handleSearch" @keyup.enter="searchSubmit" @click="goToSearchPage" />
          
          <el-dropdown v-if="userStore.isLogin" trigger="click" placement="bottom">
            <div class="user-avatar">
              <el-avatar size="small" :src="userStore.userInfo?.avatar || 'https://picsum.photos/id/237/200/200'" />
              <span class="user-name">{{ userStore.userInfo?.username || '用户' }}</span>
              <el-icon class="el-icon--right"><arrow-down /></el-icon>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item @click="$router.push('/user')">
                  <el-icon><Odometer /></el-icon>
                  账户总览
                </el-dropdown-item>
                <el-dropdown-item @click="$router.push('/user/orders')">
                  <el-icon><List /></el-icon>
                  我的订单
                </el-dropdown-item>
                <el-dropdown-item @click="$router.push('/user/collect')">
                  <el-icon><Star /></el-icon>
                  我的收藏
                </el-dropdown-item>
                <el-dropdown-item @click="$router.push('/user/address')">
                  <el-icon><location /></el-icon>
                  收货地址
                </el-dropdown-item>
                <el-dropdown-item @click="$router.push('/user/profile')">
                  <el-icon><User /></el-icon>
                  个人资料
                </el-dropdown-item>
                <el-dropdown-item @click="$router.push('/user/coupon')">
                  <el-icon><Ticket /></el-icon>
                  优惠券
                </el-dropdown-item>
                <el-dropdown-item divided @click="handleLogout">
                  <el-icon><SwitchButton /></el-icon>
                  退出登录
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
          
          <el-button v-else type="primary" size="small" @click="$router.push('/login')">登录</el-button>
        </div>
      </div>
    </el-header>

    <el-main class="main-content">
      <router-view v-slot="{ Component }">
        <transition
          name="fade-slide"
          mode="out-in"
        >
          <component :is="Component" />
        </transition>
      </router-view>
    </el-main>

    <!-- 使用新创建的Footer组件 -->
    <Footer v-if="!$route.meta.hideHeader" />
  </div>
</template>

<script setup>
import { ref, watch, computed } from 'vue'
import { useCartStore } from '@/store/cart'
import { useUserStore } from '@/store/user'
import { useRouter } from 'vue-router'
import { ArrowDown, User, Ticket, Location, SwitchButton, Star, Odometer, List } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
// 导入Footer组件
import Footer from './components/Footer.vue'

const router = useRouter()
const activeIndex = ref('/')
const cartStore = useCartStore()
const userStore = useUserStore()
const keyword = ref('')
let timer = null

// 监听路由变化，更新活跃菜单
watch(
  () => router.currentRoute.value.path,
  (newPath) => {
    activeIndex.value = newPath
  },
  { immediate: true }
)

const handleSearch = (val) => {
  if (timer) clearTimeout(timer)
  timer = setTimeout(() => {
    console.log('发起搜索请求:', val)
    // 实际项目中这里会跳转到搜索结果页
    // router.push({ path: '/products', query: { q: val } })
  }, 500) // 停止输入500ms后才触发
}

const searchSubmit = () => {
  if (keyword.value.trim()) {
    router.push({ path: '/search', query: { q: keyword.value.trim() } })
  }
}

// 点击搜索框跳转到搜索结果页面
const goToSearchPage = () => {
  router.push({ path: '/search' })
}

// 退出登录
const handleLogout = () => {
  userStore.logout()
  ElMessage.success('退出登录成功')
  router.push('/')
}
</script>

<style>
/* 全局CSS变量定义 */
:root {
  --primary-color: #ff6700; /* 淘宝橙，适合电商 */
  --secondary-color: #333;
  --background-color: #f5f7fa;
  --card-background: #fff;
  --text-primary: #333;
  --text-secondary: #999;
  --price-color: #f56c6c;
  --border-radius: 8px;
  --box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.08);
  --hover-shadow: 0 12px 24px rgba(0, 0, 0, 0.1);
}

/* 全局重置 */
* {
  box-sizing: border-box;
  margin: 0;
  padding: 0;
}

/* 全局滚动条美化 */
::-webkit-scrollbar {
  width: 8px;  /* 纵向滚动条宽 */ 
  height: 8px; /* 横向滚动条高 */ 
}

::-webkit-scrollbar-track {
  background: transparent; /* 平时隐藏轨道，显得干净 */ 
  border-radius: 4px;
}

::-webkit-scrollbar-thumb {
  background: rgba(0, 0, 0, 0.15); /* 默认淡灰色 */ 
  border-radius: 4px;
  transition: all 0.3s;
}

::-webkit-scrollbar-thumb:hover {
  background: rgba(0, 0, 0, 0.35);
}

/* 全局字体优化 */
body {
  margin: 0;
  background-color: #f4f6f8; /* 统一背景色 */
  font-family: "Helvetica Neue", Helvetica, "PingFang SC", "Hiragino Sans GB", "Microsoft YaHei", "微软雅黑", Arial, sans-serif;
  -webkit-font-smoothing: antialiased; /* 让字体边缘更顺滑 */
  color: var(--text-primary);
  line-height: 1.5;
  overflow-x: hidden;
}

/* 价格样式优化 */
.price {
  color: var(--price-color);
  font-weight: bold;
  font-size: 18px;
}

/* 标题样式优化 */
h1, h2, h3, h4, h5, h6 {
  font-weight: bold;
  color: var(--text-primary);
}

/* Element Plus 主题色重写 */
.el-button--primary {
  --el-button-bg-color: var(--primary-color);
  --el-button-border-color: var(--primary-color);
  --el-button-hover-bg-color: #ff8132;
  --el-button-hover-border-color: #ff8132;
}

/* 按钮圆角优化 */
.el-button {
  border-radius: var(--border-radius);
}

/* 输入框圆角优化 */
.el-input__wrapper {
  border-radius: var(--border-radius);
}

/* NProgress 样式自定义 */
#nprogress .bar {
  background: var(--primary-color) !important; /* 使用主题色 */
  height: 3px !important;         /* 进度条高度，3px 更有质感 */
}

/* 进度条右边的阴影光晕 */
#nprogress .peg {
  box-shadow: 0 0 10px var(--primary-color), 0 0 5px var(--primary-color) !important;
}

/* 优化：调整动画速度，默认的1s太慢了，0.5s刚刚好 */
:root {
  --animate-duration: 0.5s;
}

/* 定义全局hover效果类，用于微交互 */
.hover-effect {
  transition: all 0.3s cubic-bezier(0.25, 0.8, 0.25, 1);
}

.hover-effect:hover {
  transform: translateY(-3px); /* 向上浮动3像素 */
  box-shadow: 0 8px 15px rgba(64, 158, 255, 0.25); /* 增加投影 */
}

/* 全局页面切换动画 */
.fade-slide-enter-active,
.fade-slide-leave-active {
  transition: all 0.3s ease;
}

.fade-slide-enter-from {
  opacity: 0;
  transform: translateX(20px); /* 从右边滑入一点点 */
}

.fade-slide-leave-to {
  opacity: 0;
  transform: translateX(-20px); /* 向左边滑出一点点 */
}

/* 购物车飞入动画 */
.fly-ball {
  position: fixed;
  width: 20px;
  height: 20px;
  background: var(--primary-color);
  border-radius: 50%;
  z-index: 9999;
  /* 核心：X轴匀速，Y轴贝塞尔加速 */
  animation: moveX 0.8s linear forwards, moveY 0.8s cubic-bezier(0.5, 0, 1, 1) forwards;
  pointer-events: none;
}

/* X轴匀速移动 */
@keyframes moveX {
  to { 
    transform: translateX(var(--tx)); 
  }
}

/* Y轴贝塞尔加速移动 */
@keyframes moveY {
  to { 
    transform: translateY(var(--ty)); 
  }
}

/* 购物车图标抖动效果 */
@keyframes shake {
  0%, 100% { transform: translateX(0); }
  25% { transform: translateX(-5px); }
  75% { transform: translateX(5px); }
}
</style>

<style scoped>
/* 全局布局样式 */
.header {
  /* 必须使用 sticky 或 fixed 才能看到吸顶效果 */
  position: sticky;
  top: 0;
  z-index: 1000; /* 保证它在最上层 */
  
  /* 核心：毛玻璃特效 */
  /* 背景色必须用 rgba，且透明度不能是 1，否则看不到后面 */
  background-color: rgba(255, 255, 255, 0.8);
  
  /* 模糊滤镜 */
  backdrop-filter: blur(20px);
  -webkit-backdrop-filter: blur(20px); /* 兼容 Safari */
  
  /* 加一点点底部阴影，增强立体感 */
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.03);
  border-bottom: 1px solid rgba(0, 0, 0, 0.05);
}
.header-inner {
  width: 100%;
  max-width: 100%;
  margin: 0;
  padding: 0 20px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: 70px; /* 增加高度 */
  box-sizing: border-box;
}
.logo {
  font-size: 28px; /* 加大logo */
  font-weight: bold;
  color: var(--primary-color); /* 使用主题色 */
}
.logo span {
  color: var(--secondary-color);
}
.nav-menu {
  border-bottom: none !important;
  flex-grow: 1;
  margin-left: 60px; /* 增加间距 */
}
.search-input {
  width: 450px; /* 加大搜索框 */
  height: 44px;
  font-size: 16px;
  margin-right: 20px;
}
.user-avatar {
  display: flex;
  align-items: center;
  cursor: pointer;
  padding: 8px 12px;
  transition: all 0.3s;
}
.user-avatar:hover {
  background-color: var(--background-color);
  border-radius: var(--border-radius);
}
.user-name {
  margin: 0 8px;
  font-size: 14px;
  font-weight: bold;
}
.user-actions {
  display: flex;
  align-items: center;
  gap: 10px;
}
.main-content {
  background-color: var(--background-color); /* 浅灰背景，突出卡片 */
  min-height: 80vh;
  padding: 20px 0;
}

</style>
