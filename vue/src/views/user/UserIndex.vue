<template>
  <div class="dashboard-container">
    <div class="welcome-card">
      <div class="left-info">
        <el-avatar :size="70" :src="userInfo.avatar || 'https://picsum.photos/id/237/200/200'" class="avatar"/>
        <div class="info-text">
          <h2 class="name">{{ greeting }}{{ userInfo.username || '用户' }}</h2>
          <div class="tags">
            <el-tag size="small" effect="dark" type="warning">{{ userInfo.memberLevel || '普通会员' }}</el-tag>
            <el-tag size="small" type="info">成长值 {{ userInfo.growthValue || 0 }}</el-tag>
          </div>
        </div>
      </div>
      
      <div class="right-assets">
        <div class="asset-item">
          <div class="num">{{ formatCurrency(assets.balance) }}</div>
          <div class="label">账户余额</div>
        </div>
        <div class="asset-item">
          <div class="num">{{ assets.couponCount }}</div>
          <div class="label">优惠券</div>
        </div>
        <div class="asset-item">
          <div class="num">{{ assets.points }}</div>
          <div class="label">积分</div>
        </div>
      </div>
    </div>

    <el-card class="status-card" shadow="hover">
      <template #header>
        <div class="card-header">
          <span>我的订单</span>
          <el-button link @click="$router.push('/user/orders')">查看全部订单 <el-icon><ArrowRight /></el-icon></el-button>
        </div>
      </template>
      <div class="status-row">
        <div 
          v-for="item in orderMenus" 
          :key="item.key"
          class="status-item" 
          @click="handleMenuClick(item)"
        >
          <div class="icon-wrapper" :class="{ red: item.key === 'aftersale' }">
            <template v-if="item.key === 'completed' || item.key === 'canceled'">
              <el-icon><component :is="item.icon" /></el-icon>
            </template>
            <template v-else>
              <el-badge :value="item.count > 99 ? '99+' : item.count" :hidden="item.count <= 0">
                <el-icon><component :is="item.icon" /></el-icon>
              </el-badge>
            </template>
          </div>
          <p>{{ item.label }}</p>
        </div>
      </div>
    </el-card>

    <el-row :gutter="20" class="mt-20">
      <el-col :span="24">
        <el-card shadow="hover">
          <template #header>
            <div class="card-header">
              <span>我的收藏</span>
              <el-button link @click="$router.push('/user/collect')">查看全部收藏 <el-icon><ArrowRight /></el-icon></el-button>
            </div>
          </template>
          <div class="favorite-list" v-if="favoriteProducts.length > 0">
            <div class="fav-item" v-for="product in favoriteProducts" :key="product.id">
              <div class="fav-img-container">
                <el-image :src="product.pic" class="fav-img" fit="cover" />
                <div class="add-to-cart" @click="handleAddToCart(product)">
                  <el-icon class="cart-icon"><ShoppingCart /></el-icon>
                </div>
              </div>
              <div class="fav-name">{{ product.name }}</div>
            </div>
          </div>
          <div v-else class="empty-favorite">
            <el-empty description="暂无收藏商品" />
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { Wallet, Box, Van, ChatLineSquare, Service, ArrowRight, CircleCheckFilled, CircleCloseFilled, ShoppingCart } from '@element-plus/icons-vue'
import { getUserInfo } from '@/api/user'
import { getCollectList } from '@/api/collect'
import { getOrderStatusCount } from '@/api/order'
import { addToCart } from '@/api/cart'
import { ElMessage } from 'element-plus'

const router = useRouter()

// 用户信息
const userInfo = ref({})

// 资产信息
const assets = ref({
  balance: 0,
  couponCount: 0,
  points: 0
})

// 订单菜单配置数组
const orderMenus = ref([
  { label: '待付款', icon: Wallet, key: 'waitPay', count: 0, path: '/user/orders?status=0' },
  { label: '待发货', icon: Box, key: 'waitShip', count: 0, path: '/user/orders?status=1' },
  { label: '待收货', icon: Van, key: 'waitReceive', count: 0, path: '/user/orders?status=2' },
  { label: '待评价', icon: ChatLineSquare, key: 'waitComment', count: 0, path: '/user/orders?status=3' },
  { label: '已完成', icon: CircleCheckFilled, key: 'completed', count: 0, path: '/user/orders?status=4' },
  { label: '已取消', icon: CircleCloseFilled, key: 'canceled', count: 0, path: '/user/orders?status=5' },
  { label: '退换/售后', icon: Service, key: 'aftersale', count: 0, path: '/user/aftersale' }
])

// 收藏商品列表
const favoriteProducts = ref([])

// 加载状态
const loading = ref(false)

// 计算问候语
const greeting = computed(() => {
  const hour = new Date().getHours()
  if (hour < 6) return '凌晨好，'
  if (hour < 12) return '上午好，'
  if (hour < 14) return '中午好，'
  if (hour < 18) return '下午好，'
  return '晚上好，'
})

// 格式化货币
const formatCurrency = (amount) => {
  return parseFloat(amount || 0).toLocaleString('zh-CN', { minimumFractionDigits: 2, maximumFractionDigits: 2 })
}

// 菜单点击处理
const handleMenuClick = (item) => {
  if (item.path) {
    router.push(item.path)
  }
}

// 加载用户信息
const loadUserInfo = async () => {
  try {
    const res = await getUserInfo()
    userInfo.value = res || {}
  } catch (error) {
    console.error('获取用户信息失败:', error)
  }
}

// 加载资产信息
const loadAssets = async () => {
  try {
    // 这里应该调用真实API，暂时使用模拟数据
    assets.value = {
      balance: 1234.56,
      couponCount: 5,
      points: 1888
    }
  } catch (error) {
    console.error('获取资产信息失败:', error)
  }
}

// 加载订单统计
const loadOrderStats = async () => {
  try {
    const data = await getOrderStatusCount()
    
    // 检查data是否为数组
    if (!Array.isArray(data)) {
      console.error('API返回data不是数组:', data)
      // 使用默认值
      orderMenus.value.forEach(item => {
        item.count = 0
      })
      return
    }
    
    // 将后端返回的数据转换为统计对象
    const statusMap = {
      0: 'waitPay', // 待付款
      1: 'waitShip', // 待发货
      2: 'waitReceive', // 待收货
      3: 'waitComment', // 待评价
      4: 'completed', // 已完成
      5: 'canceled' // 已取消
    }
    
    // 初始化统计对象
    const stats = {
      waitPay: 0,
      waitShip: 0,
      waitReceive: 0,
      waitComment: 0,
      completed: 0,
      canceled: 0,
      aftersale: 0 // 退换/售后暂时设为0
    }
    
    // 遍历后端返回的数据，更新统计对象
    data.forEach(item => {
      const status = item.key_value
      const count = item.count_value
      const key = statusMap[status]
      if (key) {
        stats[key] = count
      }
    })
    
    // 将统计结果映射到orderMenus
    orderMenus.value.forEach(item => {
      if (stats[item.key] !== undefined) {
        item.count = stats[item.key]
      }
    })
  } catch (error) {
    console.error('获取订单统计失败:', error)
    // 使用默认值
    orderMenus.value.forEach(item => {
      item.count = 0
    })
  }
}

// 加载收藏商品
const loadFavoriteProducts = async () => {
  try {
    const params = {
      pageNum: 1,
      pageSize: 3 // 只获取前3个
    }
    const res = await getCollectList(params)
    
    // 检查res是否包含records数组
    if (res && res.records && Array.isArray(res.records)) {
      favoriteProducts.value = res.records.slice(0, 3) // 只显示前3个
    } else {
      favoriteProducts.value = []
    }
  } catch (error) {
    console.error('获取收藏商品失败:', error)
    favoriteProducts.value = []
  }
}

// 添加到购物车
const handleAddToCart = async (product) => {
  try {
    // 检查product对象的结构，确保有正确的字段
    console.log('当前product对象:', product)
    
    // 构建完整的购物车商品信息
    const cartItem = {
      productId: product.productId,
      productPic: product.pic,
      productName: product.name,
      productPrice: product.price,
      quantity: 1
    }
    
    console.log('准备添加到购物车的商品信息:', cartItem)
    
    // 调用购物车API，添加商品到购物车
    const result = await addToCart(cartItem)
    
    console.log('添加购物车API返回结果:', result)
    
    // 显示成功消息
    ElMessage.success('添加购物车成功')
  } catch (error) {
    console.error('添加购物车失败:', error)
    
    // 显示详细的错误信息
    if (error.response) {
      // 服务器返回了错误响应
      ElMessage.error(`添加购物车失败: ${error.response.data.message || '服务器错误'}`)
    } else if (error.request) {
      // 请求已发出，但没有收到响应
      ElMessage.error('添加购物车失败: 网络错误，请稍后重试')
    } else {
      // 请求配置出错
      ElMessage.error(`添加购物车失败: ${error.message}`)
    }
  }
}

// 加载所有数据
const loadData = async () => {
  loading.value = true
  try {
    await Promise.all([
      loadUserInfo(),
      loadAssets(),
      loadOrderStats(),
      loadFavoriteProducts()
    ])
  } finally {
    loading.value = false
  }
}

// 页面挂载时加载数据
onMounted(() => {
  loadData()
})</script>

<style lang="scss" scoped>
.dashboard-container {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

/* 顶部欢迎卡片 */
.welcome-card {
  background: #fff;
  border-radius: 8px;
  padding: 30px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  box-shadow: 0 2px 12px rgba(0,0,0,0.03);

  .left-info {
    display: flex;
    align-items: center;
    gap: 20px;
    
    .info-text {
      h2 { margin: 0 0 8px; font-size: 20px; color: #333; }
      .tags { display: flex; gap: 8px; }
    }
  }

  .right-assets {
    display: flex;
    gap: 60px;
    text-align: right;
    
    .asset-item {
      .num { font-size: 24px; font-weight: bold; color: #333; margin-bottom: 4px; }
      .label { font-size: 12px; color: #999; }
    }
  }
}

/* 订单状态卡片 */
.status-card {
  border: none;
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }
}

/* 收藏卡片 */
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.status-row {
  display: flex;
  justify-content: space-around;
  padding: 15px 0;

  .status-item {
      cursor: pointer;
      text-align: center;
      transition: transform 0.3s;

      &:hover {
        transform: translateY(-3px);
        color: #ff6b01;
      }

      .icon-wrapper {
        position: relative;
        margin-bottom: 8px;
        display: inline-block;
        width: 50px;
        height: 50px;
        background: #f2f6fc;
        border-radius: 50%;
        display: flex;
        align-items: center;
        justify-content: center;
        font-size: 24px;
        color: #409eff;
        margin: 0 auto 8px;
        
        &.red {
          color: #f56c6c;
          background: #fef0f0;
        }
        
        .el-icon {
          font-size: 24px;
        }
        
        /* Element Plus Badge 样式调整 */
        :deep(.el-badge) {
          display: inline-block;
          position: relative;
          
          .el-badge__content {
            position: absolute;
            top: -6px;
            right: -8px;
            background-color: #ff4d4f;
            color: #fff;
            font-size: 12px;
            min-width: 18px;
            height: 18px;
            line-height: 18px;
            text-align: center;
            border-radius: 10px;
            padding: 0 4px;
            border: 2px solid #fff;
            font-weight: bold;
            z-index: 10;
            box-shadow: 0 2px 4px rgba(255, 77, 79, 0.2);
          }
        }
      }

      p { font-size: 13px; color: #666; margin: 0; }
    }
}

/* 收藏列表 */
.favorite-list {
  display: flex;
  gap: 15px;
  flex-wrap: wrap;
  
  .fav-item {
    width: 120px;
    cursor: pointer;
    text-align: center;
    
    .fav-img-container {
      position: relative;
      width: 120px;
      height: 120px;
      
      .fav-img {
        width: 100%;
        height: 100%;
        border-radius: 4px;
        background: #f5f5f5;
      }
      
      .add-to-cart {
        position: absolute;
        bottom: 8px;
        right: 8px;
        width: 28px;
        height: 28px;
        background-color: rgba(255, 107, 1, 0.9);
        border-radius: 50%;
        display: flex;
        align-items: center;
        justify-content: center;
        cursor: pointer;
        opacity: 0;
        transition: opacity 0.3s ease;
        
        .cart-icon {
          font-size: 16px;
          color: white;
        }
        
        &:hover {
          background-color: #ff6b01;
          transform: scale(1.1);
        }
      }
      
      &:hover .add-to-cart {
        opacity: 1;
      }
    }
    
    .fav-name {
      font-size: 12px;
      color: #333;
      margin-top: 6px;
      white-space: nowrap;
      overflow: hidden;
      text-overflow: ellipsis;
      display: -webkit-box;
      -webkit-line-clamp: 2;
      -webkit-box-orient: vertical;
      white-space: normal;
      height: 36px;
      line-height: 18px;
    }
  }
}

/* 空收藏状态 */
.empty-favorite {
  padding: 40px 0;
  text-align: center;
}

/* 外边距 */
.mt-20 {
  margin-top: 20px;
}
</style>