<template>
  <div class="list-container">
    <el-breadcrumb separator="/" class="breadcrumb">
      <el-breadcrumb-item :to="{ path: '/' }">首页</el-breadcrumb-item>
      <el-breadcrumb-item>数码产品</el-breadcrumb-item>
      <el-breadcrumb-item>无线耳机</el-breadcrumb-item>
    </el-breadcrumb>

    <el-container>
      <el-aside width="240px" class="filter-sidebar">
        <div class="sidebar-filter">
          <div class="filter-header">
            <h3>筛选商品</h3>
            <span class="reset-btn" @click="resetAll">重置</span>
          </div>
          
          <!-- 分类筛选（单选） -->
          <div class="filter-group">
            <div class="group-title" @click="toggleGroup('category')">
              <span class="label">分类</span>
              <i class="arrow-icon" :class="{ 'is-expanded': expandedGroups.category }"></i>
            </div>
            <div class="group-options" v-show="expandedGroups.category">
              <div class="option-item" :class="{ 'is-selected': currentCategoryId === null }" @click="selectCategory(null)">
                <span class="opt-text">全部</span>
                <span v-if="currentCategoryId === null" class="check-mark">✓</span>
              </div>
              <div v-for="category in categories" :key="category.id" class="option-item" :class="{ 'is-selected': currentCategoryId === category.id }" @click="selectCategory(category.id)">
                <span class="opt-text">{{ category.name }}</span>
                <span v-if="currentCategoryId === category.id" class="check-mark">✓</span>
              </div>
            </div>
          </div>
          
          <!-- 品牌筛选（多选） -->
          <div class="filter-group">
            <div class="group-title" @click="toggleGroup('brand')">
              <span class="label">品牌</span>
              <i class="arrow-icon" :class="{ 'is-expanded': expandedGroups.brand }"></i>
            </div>
            <div class="group-options" v-show="expandedGroups.brand">
              <div class="option-item" :class="{ 'is-selected': filters.brands.includes('Apple') }" @click="toggleBrand('Apple')">
                <span class="opt-text">Apple</span>
                <span v-if="filters.brands.includes('Apple')" class="check-mark">✓</span>
              </div>
              <div class="option-item" :class="{ 'is-selected': filters.brands.includes('Sony') }" @click="toggleBrand('Sony')">
                <span class="opt-text">Sony</span>
                <span v-if="filters.brands.includes('Sony')" class="check-mark">✓</span>
              </div>
              <div class="option-item" :class="{ 'is-selected': filters.brands.includes('Bose') }" @click="toggleBrand('Bose')">
                <span class="opt-text">Bose</span>
                <span v-if="filters.brands.includes('Bose')" class="check-mark">✓</span>
              </div>
              <div class="option-item" :class="{ 'is-selected': filters.brands.includes('Xiaomi') }" @click="toggleBrand('Xiaomi')">
                <span class="opt-text">Xiaomi</span>
                <span v-if="filters.brands.includes('Xiaomi')" class="check-mark">✓</span>
              </div>
            </div>
          </div>
          
          <!-- 价格区间筛选 -->
          <div class="filter-group">
            <div class="group-title" @click="toggleGroup('price')">
              <span class="label">价格区间</span>
              <i class="arrow-icon" :class="{ 'is-expanded': expandedGroups.price }"></i>
            </div>
            <div class="group-options" v-show="expandedGroups.price">
              <div class="price-range">
                <el-input v-model="filters.minPrice" placeholder="¥" size="small" style="width: 80px" @keyup.enter="applyPriceFilter"></el-input>
                <span class="separator">-</span>
                <el-input v-model="filters.maxPrice" placeholder="¥" size="small" style="width: 80px" @keyup.enter="applyPriceFilter"></el-input>
                <el-button type="primary" size="small" circle @click="applyPriceFilter">搜索</el-button>
              </div>
            </div>
          </div>
        </div>
      </el-aside>

      <el-main class="list-main">
        <div class="sort-bar">
          <el-radio-group v-model="sortType" size="small">
            <el-radio-button label="default">综合排序</el-radio-button>
            <el-radio-button label="sales">销量优先</el-radio-button>
            <el-radio-button label="price_asc">价格 ↑</el-radio-button>
            <el-radio-button label="price_desc">价格 ↓</el-radio-button>
          </el-radio-group>
          <span class="total-count">共找到 <b>{{ total }}</b> 件商品</span>
        </div>

        <el-skeleton :loading="loading" animated :count="6">
          <template #template>
            <el-col :span="8" style="margin-bottom: 20px">
              <el-card shadow="hover" :body-style="{ padding: '0px' }">
                <el-skeleton-item variant="image" style="width: 100%; height: 200px" />
                <div style="padding: 14px">
                  <el-skeleton-item variant="h3" style="width: 50%" />
                  <div style="margin-top: 10px">
                    <el-skeleton-item variant="text" style="width: 60%" />
                  </div>
                  <div style="margin-top: 10px">
                    <el-skeleton-item variant="text" style="width: 30%" />
                  </div>
                </div>
              </el-card>
            </el-col>
          </template>
          <template #default>
            <el-row :gutter="20">
              <el-col :span="8" v-for="item in productList" :key="item.id">
                <el-card class="product-card" :body-style="{ padding: '0px' }" shadow="hover" @click="toDetail(item.id)">
                  <div class="image-wrapper">
                    <!-- 添加商品标签 -->
                    <span v-if="item.sale && item.sale > 1000" class="badge hot">热销</span>
                    <span v-else-if="item.isNew" class="badge new">新品</span>
                    <el-image :src="item.pic" fit="cover" lazy>
                      <template #error>
                      <div class="image-slot"><img :src="'/default.png'" alt="暂无图片" style="width: 100%; height: 100%; object-fit: cover;" /></div>
                    </template>
                    </el-image>
                    <div class="add-cart-overlay" @click.stop="handleAddToCart(item)">
                      <el-icon><ShoppingCart /></el-icon>
                      <span>加入购物车</span>
                    </div>
                  </div>
                  
                  <div class="card-info">
                    <h3 class="product-title text-ellipsis" v-html="item.name"></h3>
                    <p class="product-desc" v-html="item.subTitle || '官方正品 | 品质保证'"></p>
                    <div class="price-row">
                      <div class="price-box">
                        <span class="symbol">¥</span>
                        <span class="number">{{ item.price }}</span>
                      </div>
                      <span class="sales">月销 {{ item.sale || 0 }}</span>
                    </div>
                  </div>
                </el-card>
              </el-col>
            </el-row>
          </template>
        </el-skeleton>

        <div class="pagination-box">
          <el-pagination 
            background 
            layout="prev, pager, next, total" 
            :total="total" 
            :page-size="pageSize" 
            :current-page="currentPage"
            @current-change="handlePageChange"
          />
        </div>
      </el-main>
    </el-container>
  </div>
</template>

<script setup>
import { reactive, ref, onMounted, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { getProductList } from '@/api/goods'
import { getCategories } from '@/api/commend'
import { addToCart } from '@/api/cart'
import { ShoppingCart, Picture } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'

const router = useRouter()
const route = useRoute()
const loading = ref(false)
const sortType = ref('default')
const total = ref(0)
const currentPage = ref(1)
const pageSize = ref(12)

// 分类相关数据
const categories = ref([])
const currentCategoryId = ref(null)

// 筛选条件状态
const filters = reactive({
  brands: [],
  minPrice: '',
  maxPrice: ''
})

// 折叠状态管理
const expandedGroups = ref({
  category: true,
  brand: true,
  price: false
})

// 商品列表数据
const productList = ref([])

// 切换折叠状态
const toggleGroup = (groupKey) => {
  expandedGroups.value[groupKey] = !expandedGroups.value[groupKey]
}

// 选择分类
const selectCategory = (categoryId) => {
  currentCategoryId.value = categoryId
  changeCategory(categoryId)
}

// 切换品牌选择
const toggleBrand = (brand) => {
  const index = filters.brands.indexOf(brand)
  if (index > -1) {
    filters.brands.splice(index, 1)
  } else {
    filters.brands.push(brand)
  }
  currentPage.value = 1
  fetchProductList()
}

// 重置所有筛选条件
const resetAll = () => {
  currentCategoryId.value = null
  filters.brands = []
  filters.minPrice = ''
  filters.maxPrice = ''
  // 触发商品列表更新
  currentPage.value = 1
  fetchProductList()
}

// 应用价格区间筛选
const applyPriceFilter = () => {
  currentPage.value = 1
  fetchProductList()
}

// 切换分类
const changeCategory = (categoryId) => {
  currentCategoryId.value = categoryId
  currentPage.value = 1
  fetchProductList()
}

// 获取商品列表数据
const fetchProductList = async () => {
  try {
    loading.value = true
    const params = {
      pageNum: currentPage.value,
      pageSize: pageSize.value,
      sort: sortType.value,
      categoryId: currentCategoryId.value
    }
    // 处理筛选条件
    if (filters.minPrice) {
      params.minPrice = filters.minPrice
    }
    if (filters.maxPrice) {
      params.maxPrice = filters.maxPrice
    }
    if (filters.brands.length > 0) {
      params.brands = filters.brands.join(',')
    }
    // 处理搜索关键词
    if (route.query.q) {
      params.keyword = route.query.q
    }
    const data = await getProductList(params)
    productList.value = data.records
    total.value = data.total
    currentPage.value = data.current
    pageSize.value = data.size
  } catch (error) {
    console.error('获取商品列表失败：', error)
  } finally {
    loading.value = false
  }
}

// 跳转到商品详情页
const toDetail = (id) => {
  router.push(`/product/${id}`)
}

// 加入购物车
const handleAddToCart = async (item) => {
  try {
    const cartItem = {
      productId: item.id,
      productPic: item.pic,
      productName: item.name,
      productPrice: item.price,
      quantity: 1
    }
    await addToCart(cartItem)
    ElMessage({
      message: '加入购物车成功！',
      type: 'success',
      duration: 2000,
      offset: 60
    })
  } catch (error) {
    console.error('添加购物车失败:', error)
    ElMessage.error('添加购物车失败，请稍后重试')
  }
}

// 获取分类列表
const fetchCategories = async () => {
  try {
    const data = await getCategories()
    categories.value = data
  } catch (error) {
    console.error('获取分类列表失败：', error)
  }
}

// 监听页码变化
const handlePageChange = (page) => {
  currentPage.value = page
  fetchProductList()
}

// 监听排序变化
watch(sortType, () => {
  currentPage.value = 1
  fetchProductList()
})

// 初始化获取商品列表和分类列表
onMounted(() => {
  fetchCategories()
  fetchProductList()
})
</script>

<style scoped>
.list-container { width: 1200px; max-width: 100%; margin: 20px auto; padding: 0 20px; box-sizing: border-box; }
.breadcrumb { margin-bottom: 20px; text-align: left; }

/* 现代化侧边筛选栏 */
.filter-sidebar {
  margin-right: 20px;
  height: fit-content;
}

.sidebar-filter {
  background: #fff;
  border-radius: 8px;
  padding: 20px;
  box-shadow: 0 4px 12px rgba(0,0,0,0.05);
}

.filter-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.filter-header h3 {
  font-size: 16px;
  font-weight: 600;
  margin: 0;
}

.reset-btn {
  font-size: 12px;
  color: #999;
  cursor: pointer;
}

.reset-btn:hover {
  color: #ff6b01;
}

.filter-group {
  border-bottom: 1px solid #f0f0f0;
  margin-bottom: 15px;
  padding-bottom: 15px;
}

.filter-group:last-child {
  border-bottom: none;
  margin-bottom: 0;
}

.group-title {
  display: flex;
  justify-content: space-between;
  align-items: center;
  cursor: pointer;
  padding: 8px 0;
  user-select: none;
}

.group-title .label {
  font-size: 14px;
  font-weight: 600;
  color: #333;
}

.arrow-icon {
  color: #ccc;
  transition: transform 0.3s ease;
}

.arrow-icon::before {
  content: '▼';
  font-size: 10px;
}

.arrow-icon.is-expanded::before {
  transform: rotate(180deg);
}

.group-options {
  margin-top: 8px;
}

.option-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 8px 10px;
  margin: 4px 0;
  border-radius: 6px;
  cursor: pointer;
  transition: all 0.2s;
  color: #666;
  font-size: 13px;

  /* 悬停态：背景变淡灰 */
  &:hover {
    background-color: #f5f5f5;
    color: #333;
  }

  /* 选中态：核心样式 */
  &.is-selected {
    background-color: #fff7e6;
    color: #ff6b01;
    font-weight: 600;
    
    .check-mark {
      color: #ff6b01;
      animation: checkIn 0.2s ease-out;
    }
  }
}

/* 对勾弹出的微动画 */
@keyframes checkIn {
  from { opacity: 0; transform: scale(0.5); }
  to { opacity: 1; transform: scale(1); }
}

/* 价格区间样式 */
.price-range {
  display: flex;
  align-items: center;
  gap: 5px;
  padding: 10px 15px;
  background-color: #f5f7fa;
  border-radius: 6px;
  margin-top: 8px;
}

.separator {
  color: #999;
}

/* 排序栏样式 */
.sort-bar {
  background: #fff;
  padding: 15px;
  margin-bottom: 20px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.03);
}

/* 商品卡片样式 */
.product-card {
  border: 1px solid transparent; /* 预留边框位置防止抖动 */
  transition: all 0.3s cubic-bezier(0.25, 0.8, 0.25, 1); /* 贝塞尔曲线动画 */
  border-radius: 12px; /* 更圆润的边角 */
  overflow: hidden;
  margin-bottom: 20px;
  cursor: pointer;
  position: relative;
  z-index: 1;
}

.product-card:hover {
  transform: translateY(-5px); /* 上浮效果 */
  box-shadow: 0 12px 32px rgba(0,0,0,0.08); /* 加深阴影 */
  border-color: rgba(0,0,0,0.05);
  z-index: 2;
}

.image-wrapper {
  height: 240px; /* 固定高度，防止参差不齐 */
  background: #f8f8f8;
  position: relative;
  overflow: hidden;
  display: flex;
  align-items: center;
  justify-content: center;
}

.image-wrapper img {
  width: 100%;
  height: 100%;
  object-fit: contain; /* 保证图片完整显示 */
  transition: transform 0.3s;
}

.product-card:hover .image-wrapper img {
  transform: scale(1.05); /* 图片轻微放大 */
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

/* 悬停遮罩层 - 加入购物车 */
.add-cart-overlay {
  position: absolute;
  bottom: 0;
  left: 0;
  width: 100%;
  height: 40px; /* 按钮高度 */
  background: rgba(255, 107, 1, 0.9); /* 主题色半透明 */
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transform: translateY(100%); /* 初始状态在底部下方 */
  transition: transform 0.3s ease-in-out;
  z-index: 5;
  border-radius: 0 0 12px 12px; /* 与卡片边框保持一致 */
  
  .el-icon {
    margin-right: 6px;
    font-size: 18px;
  }
  
  span {
    font-size: 14px;
    font-weight: 500;
  }
  
  &:hover {
    background: #ff6b01; /* 点击时颜色加深 */
  }
}

/* 鼠标悬停在卡片上时的效果 */
.product-card:hover {
  transform: translateY(-5px); /* 上浮效果 */
  box-shadow: 0 12px 32px rgba(0,0,0,0.08); /* 加深阴影 */
  border-color: rgba(0,0,0,0.05);
  z-index: 2;
  
  img {
    transform: scale(1.05); /* 图片轻微放大，增加质感 */
  }
  
  .add-cart-overlay {
    transform: translateY(0); /* 遮罩层向上滑出 */
  }
}

/* 图片失败时的占位样式 */
.image-slot {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 100%;
  color: #909399;
}

.card-info {
  padding: 16px;
  text-align: left;
}

.product-title {
  font-size: 15px;
  color: #333;
  font-weight: 500;
  margin-bottom: 6px;
  /* 限制文字最多显示两行，超出省略 */
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  height: 42px;
  line-height: 21px;
}

.product-desc {
  font-size: 12px;
  color: #999;
  margin-bottom: 12px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

/* 价格排版 */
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

.pagination-box {
  display: flex;
  justify-content: center;
  margin-top: 30px;
}
</style>