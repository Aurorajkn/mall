<template>
  <div class="user-layout-container">
    <div class="layout-content">
      <div class="user-sidebar">
        <div class="user-brief">
          <el-avatar :size="60" :src="userStore.userInfo?.avatar || 'https://picsum.photos/id/237/200/200'" />
          <p class="username">{{ userStore.userInfo?.username || '用户' }}</p>
        </div>
        
        <el-menu 
          :default-active="activeMenu" 
          class="sidebar-menu" 
          router 
        >
          <el-menu-item index="/user">
            <el-icon><Odometer /></el-icon>
            <span>账户总览</span>
          </el-menu-item>
          <el-menu-item index="/user/orders">
            <el-icon><List /></el-icon>
            <span>
              我的订单
              <el-badge :value="pendingOrdersCount" :hidden="pendingOrdersCount === 0" />
            </span>
          </el-menu-item>
          <el-menu-item index="/user/collect">
            <el-icon><Star /></el-icon>
            <span>我的收藏</span>
          </el-menu-item>
          <el-menu-item index="/user/address">
            <el-icon><Location /></el-icon>
            <span>收货地址</span>
          </el-menu-item>
          <el-menu-item index="/user/profile">
            <el-icon><User /></el-icon>
            <span>个人资料</span>
          </el-menu-item>
          <el-menu-item index="/user/coupon">
            <el-icon><Ticket /></el-icon>
            <span>优惠券</span>
          </el-menu-item>
        </el-menu>
      </div>

      <div class="user-main">
        <router-view v-slot="{ Component }">
          <transition name="fade" mode="out-in">
            <component :is="Component" />
          </transition>
        </router-view>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed, ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { useUserStore } from '@/store/user'
import { Odometer, List, Location, User, Ticket, Star } from '@element-plus/icons-vue'
import { getOrderList } from '@/api/order'

const route = useRoute()
const userStore = useUserStore()

// 待处理订单数量（待发货+待收货）
const pendingOrdersCount = ref(0)

// 计算待处理订单数量
const calculatePendingOrders = async () => {
  try {
    const orders = await getOrderList()
    const waitShipCount = orders.filter(order => order.status === 1).length
    const waitReceiveCount = orders.filter(order => order.status === 2).length
    pendingOrdersCount.value = waitShipCount + waitReceiveCount
  } catch (error) {
    console.error('获取订单统计失败:', error)
    pendingOrdersCount.value = 0
  }
}

// 保持菜单高亮
const activeMenu = computed(() => route.path)

// 组件挂载时计算待处理订单数量
onMounted(() => {
  calculatePendingOrders()
})
</script>

<style lang="scss" scoped>
.user-layout-container {
  background: #f5f7fa;
  min-height: calc(100vh - 200px); /* 减去头部底部高度 */
  padding: 20px 0;
}

.layout-content {
  width: 1200px;
  margin: 0 auto;
  display: flex;
  gap: 20px;
}

/* 左侧侧边栏 */
.user-sidebar {
  width: 240px;
  background: #fff;
  border-radius: 8px;
  overflow: hidden;
  box-shadow: 0 2px 12px rgba(0,0,0,0.03);
  height: fit-content;

  .user-brief {
    padding: 30px 20px;
    text-align: center;
    background: #f8f9fa;
    
    .username {
      margin-top: 10px;
      font-weight: bold;
      font-size: 16px;
    }
  }

  .sidebar-menu {
    border-right: none;
    padding: 10px 0;
    
    :deep(.el-menu-item) {
      height: 50px;
      line-height: 50px;
      margin: 4px 10px;
      border-radius: 4px;
      
      &.is-active {
        background-color: #e6f7ff;
        color: #409eff;
        font-weight: bold;
      }

      &:hover {
        background-color: #f5f7fa;
      }
    }
  }
}

/* 右侧主内容区 */
.user-main {
  flex: 1;
  min-height: 600px;
}

/* 简单的淡入淡出动画 */
.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.2s ease;
}
.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}
</style>