<template>
  <div class="home-container">
    <div class="hero-section">
      <div class="hero-content">
        <CategorySidebar />

        <div class="swiper-area">
          <el-carousel height="460px" trigger="click">
            <el-carousel-item v-for="item in banners" :key="item">
              <img :src="item" class="banner-img" @error="handleImageError($event)" />
            </el-carousel-item>
          </el-carousel>
        </div>

        <div class="user-card">
          <div class="user-avatar-area" v-if="!isLogin">
            <el-avatar :size="60" src="https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png" />
            <p class="welcome">Hi, 欢迎光临</p>
            <div class="btn-group">
              <el-button round size="small" type="primary" class="hover-effect" @click="$router.push('/login')">登录</el-button>
              <el-button round size="small" class="hover-effect" @click="$router.push('/register')">注册</el-button>
            </div>
          </div>

          <div class="user-avatar-area logged-in" v-else>
            <div class="top-row">
              <el-avatar :size="50" :src="userInfo.avatar || 'https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png'" />
              <div class="user-meta">
                <div class="name" @click="$router.push('/user')">{{ userInfo.nickname || 'Admin用户' }}</div>
                <el-tag size="small" effect="dark" type="warning" round>钻石会员</el-tag>
              </div>
            </div>
            <div class="user-stats">
              <div class="stat-item" @click="$router.push('/user/orders?status=0')">
                <span>{{ orderCounts.waitPay }}</span>
                <label>待付款</label>
              </div>
              <div class="stat-item" @click="$router.push('/user/orders?status=2')">
                <span>{{ orderCounts.waitReceive }}</span>
                <label>待收货</label>
              </div>
              <div class="stat-item" @click="$router.push('/user/index')">
                <span>12</span>
                <label>优惠券</label>
              </div>
            </div>
             <div class="logout-link">
               <el-button link type="info" size="small" @click="handleLogout">退出登录</el-button>
             </div>
          </div>

          <div class="news-list">
            <div class="news-title">商城快报</div>
            <div class="news-item" v-for="i in 3" :key="i">
              <el-tag size="small" type="danger" effect="plain">热议</el-tag>
              <span class="text">iPhone 16 谍照曝光，钛金属配色...</span>
            </div>
          </div>
        </div>
      </div>
    </div>

    <div class="service-bar">
      <div class="service-item">
        <el-icon class="icon"><CircleCheck /></el-icon>
        <div class="text">
          <h3>官方自营</h3>
          <p>正品保障 放心购买</p>
        </div>
      </div>
      <div class="service-item">
        <el-icon class="icon"><Van /></el-icon>
        <div class="text">
          <h3>极速发货</h3>
          <p>24小时内 极速发货</p>
        </div>
      </div>
      <div class="service-item">
        <el-icon class="icon"><Service /></el-icon>
        <div class="text">
          <h3>无忧售后</h3>
          <p>7天无理由 退换货</p>
        </div>
      </div>
      <div class="service-item">
        <el-icon class="icon"><Ticket /></el-icon>
        <div class="text">
          <h3>天天低价</h3>
          <p>价格保护 买贵必赔</p>
        </div>
      </div>
    </div>

    <div class="floor-section">
      <div class="floor-header">
        <h2 class="title">新品首发</h2>
        
        <div class="more" @click="$router.push('/products')">查看更多 <el-icon><ArrowRight /></el-icon></div>
      </div>
      <div class="product-grid">
        <div
          class="product-card animate__animated animate__fadeInUp hover-effect"
          v-for="(product, index) in newProducts"
          :key="product.id"
          :style="{ animationDelay: index * 0.1 + 's' }"
          @click="$router.push(`/product/${product.id}`)"
        >
          <div class="img-box">
            <span v-if="index === 0" class="badge new">新品</span>
            <span v-else-if="product.sale > 1000" class="badge hot">热销</span>
            <img :src="product.pic" loading="lazy" @error="handleImageError($event)" />
            <div class="hover-overlay">
              <el-button type="primary" circle icon="ShoppingCart" size="small" @click.stop="(e) => handleAddToCart(e, product.id)"></el-button>
            </div>
          </div>
          <div class="info">
            <h3 class="name">{{ product.name }}</h3>
            <p class="desc">{{ product.subTitle }}</p>
            <div class="price-row">
              <div class="price-box">
                <span class="symbol">¥</span>
                <span class="number">{{ product.price }}</span>
              </div>
              <span class="sales">已售 {{ product.sale || 0 }}+</span>
            </div>
          </div>
        </div>
      </div>
    </div>

    <div class="floor-section">
      <div class="floor-header">
        <h2 class="title">人气推荐</h2>
        
      </div>
      <div class="product-grid">
         <div class="product-card animate__animated animate__fadeInUp hover-effect"
              v-for="(product, index) in hotProducts" 
              :key="product.id" 
              :style="{ animationDelay: index * 0.1 + 's' }"
              @click="$router.push(`/product/${product.id}`)">
           <div class="img-box">
            <span class="badge hot">热销</span>
            <img :src="product.pic" @error="handleImageError($event)" />
            <div class="hover-overlay">
              <el-button type="primary" circle icon="ShoppingCart" size="small" @click.stop="(e) => handleAddToCart(e, product.id)"></el-button>
            </div>
          </div>
           <div class="info">
             <h3 class="name">{{ product.name }}</h3>
             <p class="desc">{{ product.subTitle }}</p>
             <div class="price-row">
               <div class="price-box">
                <span class="symbol">¥</span>
                <span class="number">{{ product.price }}</span>
              </div>
              <span class="sales">已售 {{ product.sale || 0 }}+</span>
             </div>
           </div>
         </div>
       </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ArrowRight, CircleCheck, Van, Service, Ticket, ShoppingCart } from '@element-plus/icons-vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getHomeBanners } from '@/api/goods'
import { getOrderStatusCount } from '@/api/order'
import CategorySidebar from '@/components/CategorySidebar.vue'

// 轮播图数据
const banners = ref([])

const router = useRouter()
const isLogin = ref(false)
const userInfo = ref({})
const orderCounts = ref({ waitPay: 0, waitReceive: 0 })

// 检查登录状态
const checkLoginStatus = async () => {
  // 假设登录时把 token 存到了 localStorage
  const token = localStorage.getItem('token') 
  if (token) {
    isLogin.value = true
    // 这里可以是登录时存进去的用户信息 JSON
    // 如果只有 token，实际项目中通常会调用 user info API
    const userStr = localStorage.getItem('userInfo')
    if (userStr) {
      userInfo.value = JSON.parse(userStr)
    } else {
      userInfo.value = { nickname: 'Admin用户' } // 兜底模拟
    }
    // 获取订单状态数量
    await fetchOrderStatusCount()
  } else {
    isLogin.value = false
  }
}

// 获取订单状态数量
const fetchOrderStatusCount = async () => {
  try {
    console.log('开始获取订单状态数量...')
    const data = await getOrderStatusCount()
    console.log('获取到订单状态数量数据:', data)
    if (Array.isArray(data)) {
      // 转换数据格式
      const statusMap = {
        0: 'waitPay', // 待付款
        2: 'waitReceive' // 待收货
      }
      
      // 初始化订单数量
      orderCounts.value = {
        waitPay: 0,
        waitReceive: 0
      }
      
      // 更新订单数量
      data.forEach(item => {
        const status = item.key_value
        const count = item.count_value
        console.log(`处理订单状态: ${status}, 数量: ${count}`)
        const key = statusMap[status]
        if (key) {
          orderCounts.value[key] = count
          console.log(`更新${key}数量为${count}`)
        }
      })
      console.log('最终订单数量:', orderCounts.value)
    } else {
      console.error('订单状态数量数据格式错误:', data)
    }
  } catch (error) {
    console.error('获取订单状态数量失败:', error)
  }
}

// 退出登录
const handleLogout = () => {
  localStorage.removeItem('token')
  localStorage.removeItem('userInfo')
  isLogin.value = false
  ElMessage.success('退出成功')
  // 刷新当前页面或者跳转
  // router.go(0) 
}

// 获取轮播图数据
const fetchBanners = async () => {
  try {
    console.log('开始获取轮播图数据...')
    const data = await getHomeBanners()
    console.log('获取到轮播图数据：', data)
    if (Array.isArray(data)) {
      banners.value = data.map(item => item.pic)
      console.log('处理后的轮播图数据：', banners.value)
    } else {
      console.error('轮播图数据格式错误：', data)
      // 使用默认图片
      banners.value = [
        'https://img13.360buyimg.com/pop/s1180x940_jfs/t1/213518/16/36423/83546/66666872F0f60741c/7e32958428580f4f.jpg.avif',
        'https://img20.360buyimg.com/pop/s1180x940_jfs/t1/237583/28/18264/63038/66627f12F2197171d/15053228a01f5d21.jpg.avif'
      ]
    }
  } catch (error) {
    console.error('获取轮播图失败：', error)
    // 使用默认图片
    banners.value = [
      'https://img13.360buyimg.com/pop/s1180x940_jfs/t1/213518/16/36423/83546/66666872F0f60741c/7e32958428580f4f.jpg.avif',
      'https://img20.360buyimg.com/pop/s1180x940_jfs/t1/237583/28/18264/63038/66627f12F2197171d/15053228a01f5d21.jpg.avif'
    ]
  }
}

onMounted(() => {
  checkLoginStatus()
  fetchBanners()
})

// 处理图片加载失败
const handleImageError = (event) => {
  event.target.src = '/default.png';
  event.target.onerror = null;
};



// 加入购物车
const handleAddToCart = (event, productId) => {
  event.stopPropagation();
  ElMessage.success('已加入购物车');
  console.log('加入购物车:', productId);
};

// 模拟商品数据
const newProducts = ref([
  { id: 101, name: 'X-Phone 15 Pro', subTitle: '钛金属原色', price: 8999, sale: 500, pic: 'https://img14.360buyimg.com/n0/jfs/t1/156906/18/41270/66426/6656e4c0F54c3046f/c28e85496660634c.jpg' },
  { id: 102, name: 'MacBook Air M3', subTitle: '轻薄随行', price: 10999, sale: 200, pic: 'https://img12.360buyimg.com/n0/jfs/t1/236109/23/15474/59480/6661332aF16e87f22/5b21695663673c88.jpg' },
  { id: 103, name: 'Sony WH-1000XM5', subTitle: '降噪新境界', price: 2499, sale: 1500, pic: 'https://img14.360buyimg.com/n0/jfs/t1/204037/22/33633/50212/6513e9a7F08197e3a/244304917a102755.jpg' },
  { id: 104, name: 'DJI Pocket 3', subTitle: '一英寸底', price: 3499, sale: 800, pic: 'https://img12.360buyimg.com/n0/jfs/t1/224219/18/8871/58266/653a1a36F9a71092e/8b7596a2f0732431.jpg' },
])

const hotProducts = ref([
  ...newProducts.value // 为了演示方便，直接复制
])
</script>

<style lang="scss" scoped>
.home-container {
  /* 背景色设为淡灰，突出卡片 */
  background: #f5f5f5;
  min-height: 100vh;
  padding-bottom: 40px;
}

/* 1. 黄金区域 */
.hero-section {
  background: #fff;
  padding-bottom: 20px;
  
  .hero-content {
    width: 1200px;
    margin: 0 auto;
    position: relative;
    display: flex;
    justify-content: space-between;
    padding-top: 20px;
    height: 480px;
  }
}

.category-menu {
  width: 190px;
  background: #2b2e33;
  color: #fff;
  height: 460px;
  padding: 10px 0;
  border-radius: 6px 0 0 6px;
  
  ul {
    list-style: none;
    padding: 0;
    margin: 0;
    
    li {
      height: 45px;
      line-height: 45px;
      padding: 0 20px;
      display: flex;
      justify-content: space-between;
      align-items: center;
      cursor: pointer;
      font-size: 14px;
      transition: background 0.2s;
      
      &:hover {
        background: #409eff;
      }
    }
  }
}

.swiper-area {
  flex: 1;
  margin: 0 10px;
  
  .banner-img {
    width: 100%;
    height: 100%;
    object-fit: cover;
    border-radius: 6px; /* 只有右侧圆角 */
  }
}

.user-card {
  width: 240px;
  background: #fff;
  height: 460px;
  display: flex;
  flex-direction: column;
  
  .user-avatar-area {
    padding: 30px 20px;
    text-align: center;
    background: #fdfdfd;
    border-bottom: 1px solid #eee;
    
    .welcome {
      margin: 10px 0;
      font-size: 14px;
      color: #333;
    }
    
    .btn-group {
      display: flex;
      justify-content: center;
      gap: 10px;
    }
    
    /* 已登录状态的特殊样式 */
    &.logged-in {
      padding: 20px 15px;
      
      .top-row {
        display: flex;
        align-items: center;
        gap: 15px;
        margin-bottom: 20px;
        padding-left: 10px;
        
        .user-meta {
          text-align: left;
          .name { 
            font-weight: bold; 
            font-size: 15px; 
            margin-bottom: 4px;
            cursor: pointer;
            &:hover { color: #409eff; }
          }
        }
      }

      .user-stats {
        display: flex;
        justify-content: space-around;
        margin-bottom: 15px;
        
        .stat-item {
          text-align: center;
          cursor: pointer;
          &:hover span { color: #e4393c; }
          
          span { display: block; font-weight: bold; font-size: 16px; color: #333; margin-bottom: 2px; }
          label { font-size: 12px; color: #999; }
        }
      }

      .logout-link {
        border-top: 1px dashed #eee;
        padding-top: 10px;
        text-align: center;
      }
    }
  }

  .news-list {
    flex: 1;
    padding: 15px;
    
    .news-title {
      font-weight: bold;
      margin-bottom: 10px;
      font-size: 14px;
    }
    
    .news-item {
      margin-bottom: 8px;
      font-size: 12px;
      color: #666;
      white-space: nowrap;
      overflow: hidden;
      text-overflow: ellipsis;
      cursor: pointer;
      
      &:hover { color: #409eff; }
      
      .el-tag { margin-right: 5px; height: 20px; padding: 0 4px; }
    }
  }
}

/* 2. 服务条 */
.service-bar {
  width: 1200px;
  margin: 20px auto;
  background: #fff;
  padding: 30px;
  border-radius: 8px;
  display: flex;
  justify-content: space-around;
  box-shadow: 0 2px 12px rgba(0,0,0,0.03);
  
  .service-item {
    display: flex;
    align-items: center;
    gap: 15px;
    
    .icon {
      font-size: 40px;
      color: #409eff;
    }
    
    .text {
      h3 { margin: 0 0 5px; font-size: 16px; color: #333; }
      p { margin: 0; font-size: 12px; color: #999; }
    }
  }
}

/* 3. 楼层通用样式 */
.floor-section {
  width: 1200px;
  margin: 30px auto;
  
  .floor-header {
    display: flex;
    align-items: baseline;
    margin-bottom: 20px;
    
    .title { font-size: 24px; color: #333; margin: 0 10px 0 0; }
    .sub-title { font-size: 14px; color: #999; flex: 1; }
    .more {
      font-size: 14px;
      color: #666;
      cursor: pointer;
      display: flex;
      align-items: center;
      &:hover { color: #409eff; }
    }
  }
}

/* 4. 商品网格 (重点美化) */
.product-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr); /* 4列 */
  gap: 20px;
  
  .product-card {
    background: #fff;
    border-radius: 12px; /* 更圆润的边角 */
    overflow: hidden;
    cursor: pointer;
    transition: all 0.3s cubic-bezier(0.25, 0.8, 0.25, 1); /* 贝塞尔曲线动画 */
    border: 1px solid transparent;
    position: relative;
    z-index: 1;
    
    &:hover {
      transform: translateY(-5px); /* 上浮效果 */
      box-shadow: 0 12px 32px rgba(0,0,0,0.08); /* 加深阴影 */
      z-index: 2;
    }
    
    .img-box {
      height: 240px;
      position: relative;
      background: #f8f8f8;
      display: flex;
      justify-content: center;
      align-items: center;
      overflow: hidden;
      
      img {
        max-width: 90%;
        max-height: 90%;
        object-fit: contain;
        transition: transform 0.3s;
      }

      /* 图片放大微动效 */
      &:hover img {
        transform: scale(1.05);
      }

      /* 营销角标 */
      .badge {
        position: absolute;
        top: 10px;
        left: 10px;
        padding: 4px 10px;
        border-radius: 4px 12px 12px 4px; /* 异形圆角 */
        color: #fff;
        font-size: 12px;
        font-weight: bold;
        z-index: 10;
        box-shadow: 0 2px 6px rgba(0,0,0,0.2);
        transition: all 0.3s;
      }

      /* 不同类型的角标颜色 */
      .badge.new { background: linear-gradient(135deg, #26aefc, #0077ff); } /* 蓝色系 */
      .badge.hot { background: linear-gradient(135deg, #ff9a44, #fc6076); } /* 橙红色系 */
      .badge.sale { background: linear-gradient(135deg, #ff4d4f, #d9363e); } /* 纯红系 */

      /* 悬停遮罩层 */
      .hover-overlay {
        position: absolute;
        bottom: 0;
        left: 0;
        width: 100%;
        height: 60px; /* 遮住底部一部分 */
        background: linear-gradient(to top, rgba(0,0,0,0.1), transparent);
        display: flex;
        align-items: center;
        justify-content: center;
        opacity: 0; /* 默认隐藏 */
        transition: opacity 0.3s;
        z-index: 5;
      }

      &:hover .hover-overlay {
        opacity: 1;
      }
    }
    
    .info {
      padding: 16px;
      text-align: left;
      
      .name {
        margin: 0 0 6px; 
        font-size: 15px;
        color: #333;
        font-weight: 500;
        /* 限制文字最多显示两行，超出省略 */
        display: -webkit-box;
        -webkit-line-clamp: 2;
        -webkit-box-orient: vertical;
        overflow: hidden;
        height: 42px;
        line-height: 21px;
      }
      
      .desc {
        margin: 0 0 12px;
        font-size: 12px;
        color: #999;
        white-space: nowrap;
        overflow: hidden;
        text-overflow: ellipsis;
      }
      
      .price-row {
        display: flex;
        align-items: baseline;
        justify-content: space-between;
      }

      .price-box {
        color: #ff6b01; /* 醒目的主题色 */
        font-weight: bold;
        display: flex;
        align-items: baseline;
      }

      .symbol {
        font-size: 14px; /* 符号小一点 */
        margin-right: 2px;
      }

      .number {
        font-size: 20px; /* 数字大一点 */
        letter-spacing: -0.5px; /* 数字紧凑点 */
      }

      .sales {
        font-size: 12px;
        color: #ccc;
      }
    }
  }
}
</style>