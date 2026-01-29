<template>
  <div class="home-container">
    <!-- 轮播图区域 -->
    <div class="hero-section">
      <el-carousel height="460px" class="main-carousel">
        <el-carousel-item v-for="(img, index) in bannerImages" :key="index">
          <img :src="img" alt="banner" class="carousel-img" />
        </el-carousel-item>
      </el-carousel>
    </div>

    <!-- 服务保障栏 -->
    <div class="service-bar">
      <div class="service-item">
        <el-icon :size="24"><CircleCheck /></el-icon>
        <div class="text">
          <h3>正品保证</h3>
          <p>品牌授权 假一赔十</p>
        </div>
      </div>
      <div class="service-item">
        <el-icon :size="24"><Van /></el-icon>
        <div class="text">
          <h3>极速发货</h3>
          <p>当日下单 次日送达</p>
        </div>
      </div>
      <div class="service-item">
        <el-icon :size="24"><Service /></el-icon>
        <div class="text">
          <h3>无忧售后</h3>
          <p>7天无理由退换货</p>
        </div>
      </div>
      <div class="service-item">
        <el-icon :size="24"><Trophy /></el-icon>
        <div class="text">
          <h3>天天低价</h3>
          <p>价格保护 买贵必赔</p>
        </div>
      </div>
    </div>

    <!-- 分类导航 -->
    <div class="category-nav">
      <div class="category-item" v-for="category in levelOneCategories" :key="category.id" @click="goToCategoryList(category.id)">
        {{ category.name }}
      </div>
    </div>

    <!-- 热门推荐 -->
    <div class="floor-section">
      <div class="section-header">
        <span class="line"></span>
        <h2>热门推荐</h2>
        <span class="sub-title">HOT RECOMMEND</span>
        <span class="line"></span>
      </div>

      <div class="product-grid">
        <div v-for="product in products" :key="product.id" class="product-card" @click="goToDetail(product.id)">
          <div class="img-wrapper">
            <el-image :src="product.img" fit="cover" lazy>
              <template #error>
                <div class="image-slot">
                  <el-icon><Picture /></el-icon>
                </div>
              </template>
            </el-image>
          </div>
          <div class="info">
            <h3 class="name">{{ product.title }}</h3>
            <p class="desc">品质保证，值得信赖</p>
            <div class="bottom">
              <span class="price"><i>¥</i>{{ product.price }}</span>
              <span class="sales">月销 {{ Math.floor(Math.random() * 500) + 50 }}+</span>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getLevelOneCategories } from '@/api/commend'
import { CircleCheck, Van, Service, Trophy, Picture } from '@element-plus/icons-vue'

// 导入轮播图图片
import banner1 from '@/picture/生成电商轮播图.png'
import banner2 from '@/picture/生成电商轮播图 (1).png'
import banner3 from '@/picture/生成电商轮播图 (2).png'
import banner4 from '@/picture/生成电商轮播图 (3).png'

const router = useRouter()

// 轮播图图片数组
const bannerImages = ref([
  banner1,
  banner2,
  banner3,
  banner4
])

// 分类相关数据
const levelOneCategories = ref([])

// 获取一级分类列表
const fetchLevelOneCategories = async () => {
  try {
    const data = await getLevelOneCategories()
    levelOneCategories.value = data
  } catch (error) {
    console.error('获取一级分类列表失败：', error)
  }
}

// 跳转到分类商品列表
const goToCategoryList = (categoryId) => {
  router.push({ path: '/product/list', query: { categoryId } })
}

// 模拟数据
const products = reactive([
  { id: 1, title: '极简无线耳机 Noise Cancel', price: '1299.00', img: 'https://picsum.photos/seed/headphone/300/300' },
  { id: 2, title: '智能运动手表 Pro', price: '899.00', img: 'https://picsum.photos/seed/watch/300/300' },
  { id: 3, title: '机械键盘 Cherry轴', price: '459.00', img: 'https://picsum.photos/seed/keyboard/300/300' },
  { id: 4, title: '4K 高清显示器', price: '2199.00', img: 'https://picsum.photos/seed/display/300/300' },
])

const goToDetail = (id) => {
  router.push(`/product/${id}`)
}

// 页面加载时获取分类列表
onMounted(() => {
  fetchLevelOneCategories()
})
</script>

<style scoped>
/* 定义变量，方便统一修改 */
:root {
  --primary-color: var(--primary-color, #ff6700); /* 主色调，使用全局变量 */
  --bg-color: #f5f7fa;      /* 全局背景灰 */
  --card-bg: #ffffff;       /* 卡片白 */
  --text-main: #303133;     /* 主标题黑 */
  --text-sub: #909399;      /* 副标题灰 */
  --price-color: #f56c6c;   /* 价格红 */
  --width-desktop: 1200px;  /* 核心内容宽度 */
}

.home-container {
  background-color: var(--bg-color); /* 给整个页面一个浅灰背景 */
  min-height: 100vh;
  padding-bottom: 40px;
}

/* --- 1. 轮播图区域 --- */
.hero-section {
  width: var(--width-desktop);
  margin: 20px auto; /* 居中且上下留白 */
  border-radius: 12px;
  overflow: hidden; /* 只有加了这个，图片的圆角才生效 */
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08); /* 增加立体感 */
}

.main-carousel {
  background: #fff;
}

.carousel-img {
  width: 100%;
  height: 460px;
  object-fit: cover; /* 关键！保持图片比例，裁剪多余部分 */
  object-position: center;
}

/* --- 2. 服务保障条 (让页面更饱满) --- */
.service-bar {
  width: var(--width-desktop);
  margin: 0 auto 30px;
  background: #fff;
  padding: 20px 0;
  border-radius: 8px;
  display: flex;
  justify-content: space-around;
  box-shadow: 0 2px 8px rgba(0,0,0,0.04);
}

.service-item {
  display: flex;
  align-items: center;
  gap: 12px;
  transition: transform 0.3s;
  cursor: default;
}

.service-item:hover {
  transform: translateY(-3px); /* 鼠标放上去微微上浮 */
}

.service-item .el-icon {
  color: var(--primary-color);
  background: rgba(var(--primary-color), 0.1);
  padding: 8px;
  border-radius: 50%;
  box-sizing: content-box;
}

.service-item .text {
  h3 {
    font-size: 16px;
    color: var(--text-main);
    margin: 0 0 4px 0;
    font-weight: 600;
  }
  p {
    font-size: 12px;
    color: var(--text-sub);
    margin: 0;
  }
}

/* --- 3. 分类导航样式 --- */
.category-nav {
  width: var(--width-desktop);
  margin: 0 auto 30px;
  display: flex;
  justify-content: space-around;
  background-color: #fff;
  padding: 20px 0;
  border-radius: 8px;
  box-shadow: 0 2px 12px rgba(0,0,0,0.05);
}

.category-item {
  cursor: pointer;
  padding: 10px 20px;
  border-radius: 20px;
  transition: all 0.3s;
  font-size: 16px;
  font-weight: 500;
}

.category-item:hover {
  background-color: #f0f0f0;
  color: var(--primary-color);
  transform: translateY(-2px);
}

/* --- 4. 楼层标题设计 --- */
.section-header {
  width: var(--width-desktop);
  margin: 40px auto 20px;
  text-align: center;
  position: relative;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 15px;
}

.section-header h2 {
  font-size: 28px;
  color: var(--text-main);
  margin: 0;
  font-weight: 700;
  letter-spacing: 1px;
}

.section-header .sub-title {
  font-size: 12px;
  color: #c0c4cc;
  font-weight: 300;
  position: absolute;
  bottom: -15px; /* 把英文放到中文下面 */
  letter-spacing: 2px;
}

/* 两侧的装饰线条 */
.section-header .line {
  display: block;
  width: 60px;
  height: 3px;
  background: linear-gradient(90deg, transparent, var(--primary-color));
}

.section-header .line:last-child {
  background: linear-gradient(90deg, var(--primary-color), transparent);
}

/* --- 5. 商品网格 (关键美化部分) --- */
.product-grid {
  width: var(--width-desktop);
  margin: 0 auto;
  display: grid;
  /* 自动适应列数，每列最小230px，铺满整行 */
  grid-template-columns: repeat(auto-fill, minmax(230px, 1fr));
  gap: 20px; /* 卡片之间的间距 */
}

.product-card {
  background: #fff;
  border-radius: 8px;
  overflow: hidden;
  cursor: pointer;
  transition: all 0.3s ease;
  border: 1px solid #ebeef5;
}

/* 悬停效果：上浮 + 阴影加深 */
.product-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 12px 24px rgba(0, 0, 0, 0.1);
  border-color: transparent;
  
  .img-wrapper img {
    transform: scale(1.05); /* 图片微微放大 */
  }
}

.img-wrapper {
  height: 200px;
  width: 100%;
  overflow: hidden;
  background: #f5f7fa;
  position: relative;
  
  /* 处理 el-image 组件样式 */
  :deep(.el-image) {
    width: 100%;
    height: 100%;
  }

  img {
    transition: transform 0.5s; /* 图片放大动画 */
  }

  /* 图片加载失败的占位 */
  .image-slot {
    display: flex;
    justify-content: center;
    align-items: center;
    width: 100%;
    height: 100%;
    background: #f0f2f5;
    color: #909399;
    font-size: 30px;
  }
}

.info {
  padding: 15px;
}

.name {
  font-size: 14px;
  color: var(--text-main);
  margin: 0 0 8px;
  /* 限制显示两行，超出省略号 */
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  height: 40px; /* 保持卡片高度一致 */
  line-height: 20px;
}

.desc {
  font-size: 12px;
  color: var(--text-sub);
  margin-bottom: 12px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.bottom {
  display: flex;
  justify-content: space-between;
  align-items: baseline;
}

.price {
  color: var(--price-color);
  font-size: 18px;
  font-weight: bold;
  
  i {
    font-style: normal;
    font-size: 12px;
    margin-right: 2px;
  }
}

.sales {
  font-size: 12px;
  color: #999;
}
</style>