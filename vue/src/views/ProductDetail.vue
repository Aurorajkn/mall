<template>
  <div class="product-detail-container">
    <div class="breadcrumb-area" v-if="product">
      <el-breadcrumb separator="/">
        <el-breadcrumb-item :to="{ path: '/' }">首页</el-breadcrumb-item>
        <el-breadcrumb-item :to="{ path: '/products' }">全部商品</el-breadcrumb-item>
        <el-breadcrumb-item>{{ product.categoryName || '数码产品' }}</el-breadcrumb-item>
        <el-breadcrumb-item>{{ product.name }}</el-breadcrumb-item>
      </el-breadcrumb>
    </div>

    <div class="main-product-area" v-if="product">
      <el-row :gutter="40">
        <el-col :span="10">
          <div class="gallery-wrapper">
            <el-carousel height="450px" :interval="3000" arrow="always" indicator-position="outside">
              <el-carousel-item v-for="(image, index) in imageList" :key="index">
                <el-image 
                  :src="image" 
                  alt="product" 
                  fit="cover" 
                  class="main-image" 
                  lazy 
                  :placeholder="'https://via.placeholder.com/450x450?text=Loading...'"
                >
                  <template #error>
                     <div class="image-slot"><el-icon><Picture /></el-icon></div>
                  </template>
                </el-image>
              </el-carousel-item>
            </el-carousel>
            <div class="thumbnail-list" v-if="imageList.length > 0">
              <div 
                class="thumb-item" 
                v-for="(image, index) in imageList" 
                :key="index"
                :class="{ active: currentImageIndex === index }"
                @click="currentImageIndex = index"
              >
                <img :src="image" lazy :placeholder="'https://via.placeholder.com/80x80?text=Loading...'" @error="handleImageError($event)" />
              </div>
            </div>
          </div>
        </el-col>

        <el-col :span="14">
          <div class="product-info-panel">
            <h1 class="title">{{ product.name }}</h1>
            <p class="subtitle">{{ product.subTitle || '官方正品 | 极速发货 | 售后无忧' }}</p>

            <div class="price-box">
              <div class="price-row">
                <span class="label">活动价</span>
                <span class="currency">¥</span>
                <span class="amount">{{ product.price }}</span>
                <el-tag type="danger" effect="plain" size="small" class="discount-tag">限时特惠</el-tag>
              </div>
              <div class="meta-row">
                <span><i class="el-icon-view"></i> 销量 {{ product.sale || 999 }}+</span>
                <el-divider direction="vertical" />
                <span>评价 4.9分</span>
              </div>
            </div>

            <div class="sku-selector">
              <!-- 动态规格选项 -->
              <div class="sku-row" v-for="spec in productSpecs" :key="spec.name">
                <span class="sku-label">{{ spec.name }}</span>
                <div class="sku-options">
                  <div 
                    class="sku-item" 
                    v-for="option in spec.options" 
                    :key="option"
                    :class="{ 
                      active: selectedSpecs[spec.name] === option, 
                      disabled: false // 假设目前所有规格都有货，后续可根据实际数据添加库存判断
                    }"
                    @click="selectedSpecs[spec.name] = option"
                  >
                    {{ option }}
                    <span v-if="selectedSpecs[spec.name] === option" class="corner-mark">✓</span>
                  </div>
                </div>
              </div>
              
              <div class="sku-row">
                <span class="sku-label">购买数量</span>
                <el-input-number v-model="num" :min="1" :max="product.stock || 99" />
              </div>
            </div>

            <div class="action-buttons">
              <el-button size="large" class="btn-cart" plain @click="handleAddToCart">加入购物车</el-button>
              <el-button size="large" type="danger" class="btn-buy" @click="$router.push('/checkout')">立即购买</el-button>
              <el-button 
                size="large" 
                :icon="isCollected ? StarFilled : Star"
                @click="toggleCollect"
                :loading="collectLoading"
                :class="isCollected ? 'btn-collected' : 'btn-collect'"
              >
                {{ isCollected ? '已收藏' : '收藏' }}
              </el-button>
            </div>

            <div class="service-guarantee">
              <div class="service-item"><el-icon color="#67C23A"><CircleCheckFilled /></el-icon> 官方自营</div>
              <div class="service-item"><el-icon color="#67C23A"><CircleCheckFilled /></el-icon> 闪电退款</div>
              <div class="service-item"><el-icon color="#67C23A"><CircleCheckFilled /></el-icon> 赠运费险</div>
            </div>
          </div>
        </el-col>
      </el-row>
    </div>

    <div class="bottom-tabs" v-if="product">
      <el-tabs type="border-card">
        <el-tab-pane label="商品介绍">
          <div class="product-detail-html" v-html="formattedDescription"></div>
        </el-tab-pane>
        <el-tab-pane label="商品评价"><template #label>
          商品评价
        </template>
          <ProductComments />
        </el-tab-pane>
      </el-tabs>
    </div>
    
    <!-- 相关商品推荐 -->
    <div class="related-products" v-if="relatedProducts.length > 0">
      <h3 class="related-title">相关商品推荐</h3>
      <el-row :gutter="20">
        <el-col :span="6" v-for="item in relatedProducts" :key="item.id">
          <el-card shadow="hover" :body-style="{ padding: '0px' }" class="product-item" @click="toDetail(item.id)">
            <el-image :src="item.pic" class="p-img" lazy fit="cover">
            <template #error>
               <div class="image-slot"><img :src="'/default.png'" alt="暂无图片" class="p-img" /></div>
            </template>
          </el-image>
            <div class="p-info">
              <div class="p-price">¥ {{ item.price }}</div>
              <div class="p-name">{{ item.name }}</div>
              <div class="p-sales">月销 {{ item.sale }}+</div>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </div>
    
    <!-- 加载骨架屏 -->
    <el-skeleton v-else :rows="10" animated />
  </div>
</template>

<script setup>
import { ref, onMounted, watch, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { ShoppingCart, Star, StarFilled } from '@element-plus/icons-vue'
import { useRoute } from 'vue-router'
import { addToCart } from '@/api/cart'
import { getProductDetail, getProductList } from '@/api/goods'
import { getCommendPage, getCommendList, addCommend } from '@/api/commend'
import { addCollect, cancelCollect, checkCollect } from '@/api/collect'
import ProductComments from '@/components/ProductComments.vue'

const route = useRoute()
const product = ref(null)
const num = ref(1)

// 图片轮播相关数据
const imageList = ref([])
const currentImageIndex = ref(0)

// 商品规格相关数据
const productSpecs = ref([])
const selectedSpecs = ref({})

// 相关商品推荐数据
const relatedProducts = ref([])
const relatedProductsLoading = ref(false)

// 商品评论相关数据
const commendList = ref([])
const commendTotal = ref(0)
const commendCurrentPage = ref(1)
const commendPageSize = ref(10)
const commendLoading = ref(false)

// 收藏相关数据
const isCollected = ref(false)
const collectLoading = ref(false)

// 评价表单相关数据
const commentFormRef = ref()
const commentForm = ref({
  rating: null,
  content: ''
})

// 处理图片加载失败
const handleImageError = (event) => {
  // 使用本地默认图片，确保可靠访问
  event.target.src = '/default.png';
  event.target.onerror = null;
};

// 评价表单验证规则
const commentRules = ref({
  rating: [
    { required: true, message: '请选择评分', trigger: 'change' }
  ],
  content: [
    { required: true, message: '请输入评价内容', trigger: 'blur' },
    { min: 5, message: '评价内容不能少于5个字符', trigger: 'blur' }
  ]
})

// 评价提交状态
const commentSubmitting = ref(false)

// 格式化日期
const formatDate = (date) => {
  if (!date) return ''
  const d = new Date(date)
  return `${d.getFullYear()}-${(d.getMonth() + 1).toString().padStart(2, '0')}-${d.getDate().toString().padStart(2, '0')} ${d.getHours().toString().padStart(2, '0')}:${d.getMinutes().toString().padStart(2, '0')}`
}

// 解析商品图片列表
const parseProductImages = (product) => {
  const images = []
  
  // 清理图片URL的辅助函数
  const cleanImageUrl = (url) => {
    if (!url) return ''
    // 去除字符串前后的空格、引号、反引号等特殊字符
    return url.trim().replace(/^['`"]|['`"]$/g, '')
  }
  
  // 处理主图
  if (product.pic) {
    const cleanedPic = cleanImageUrl(product.pic)
    if (cleanedPic) {
      images.push(cleanedPic)
    }
  }
  
  // 处理相册图片
  if (product.albumPics) {
    // 先清理albumPics字符串，再按逗号分割
    const cleanedAlbumPics = cleanImageUrl(product.albumPics)
    const albumImages = cleanedAlbumPics.split(',').map(cleanImageUrl)
    images.push(...albumImages.filter(img => img && img.trim()))
  }
  
  // 如果没有图片，使用默认图片
  if (images.length === 0) {
    images.push('https://picsum.photos/id/237/800/800')
  }
  
  return images
}

// 解析商品规格
const parseProductSpecs = (product) => {
  // 这里假设商品有一个specs字段，格式为JSON数组字符串
  // 如果没有specs字段或解析失败，返回空数组
  
  try {
    if (product.specs) {
      const specs = JSON.parse(product.specs)
      // 确保返回的是数组
      if (Array.isArray(specs)) {
        return specs
      } else if (specs && specs.specs && Array.isArray(specs.specs)) {
        // 兼容旧格式：{"specs": [...]}的情况
        return specs.specs
      }
    }
  } catch (error) {
    console.error('解析商品规格失败：', error)
  }
  
  return []
}

// 初始化默认规格选择
const initDefaultSpecs = (specs) => {
  const defaultSelection = {}
  if (Array.isArray(specs) && specs.length > 0) {
    specs.forEach(spec => {
      if (spec.options && Array.isArray(spec.options) && spec.options.length > 0) {
        defaultSelection[spec.name] = spec.options[0]
      }
    })
  }
  return defaultSelection
}

// 获取商品详情
const fetchProductDetail = async () => {
  try {
    commendLoading.value = true
    const id = route.params.id || 1
    const data = await getProductDetail(id)
    product.value = data
    // 解析商品图片列表
    imageList.value = parseProductImages(data)
    // 解析商品规格
    productSpecs.value = parseProductSpecs(data)
    // 初始化默认规格选择
    selectedSpecs.value = initDefaultSpecs(productSpecs.value)
  } catch (error) {
    // 更友好的错误提示
    ElMessage.warning('当前网络不稳定，正在显示默认商品信息...')
    console.error('获取商品详情失败：', error)
    
    // 提供更完整的默认商品数据，让页面可以正常显示
    product.value = {
      name: '默认商品',
      subTitle: '当前商品数据加载失败，显示默认信息',
      price: 0,
      originalPrice: 0,
      brand: '未知品牌',
      stock: 0,
      sale: 0,
      description: '<p>商品详情加载失败，请稍后重试</p>',
      specs: '{}',
      pic: 'https://picsum.photos/id/237/800/800',
      albumPics: 'https://picsum.photos/id/237/800/800,https://picsum.photos/id/238/800/800'
    }
    
    // 使用默认图片
    imageList.value = ['https://picsum.photos/id/237/800/800', 'https://picsum.photos/id/238/800/800']
    // 使用默认规格
    productSpecs.value = parseProductSpecs({ specs: '{}' })
    selectedSpecs.value = initDefaultSpecs(productSpecs.value)
  } finally {
    commendLoading.value = false
  }
}

// 获取商品评论
const fetchCommendList = async () => {
  try {
    commendLoading.value = true
    const id = route.params.id || 1
    // 先尝试使用分页API
    try {
      const params = {
        pageNum: commendCurrentPage.value,
        pageSize: commendPageSize.value
      }
      const data = await getCommendPage(id, params)
      console.log('商品评论分页API返回数据：', data)
      // 确保records字段存在
      if (data && data.records) {
        commendList.value = data.records
        console.log('商品评论列表：', commendList.value)
        // 确保total字段存在
        if (data.total !== undefined) {
          commendTotal.value = data.total
        } else {
          commendTotal.value = data.records.length
        }
        // 确保current字段存在
        if (data.current) {
          commendCurrentPage.value = data.current
        }
        // 确保size字段存在
        if (data.size) {
          commendPageSize.value = data.size
        }
      } else {
        // 兼容旧版API返回格式
        commendList.value = data || []
        commendTotal.value = data ? data.length : 0
      }
    } catch (pageError) {
      // 如果分页API失败，尝试使用普通列表API
      console.error('分页API失败，尝试使用普通列表API：', pageError)
      const data = await getCommendList(id)
      console.log('商品评论普通API返回数据：', data)
      commendList.value = data || []
      commendTotal.value = data ? data.length : 0
    }
    // 为每条评论添加默认值，防止字段缺失
    commendList.value = commendList.value.map(item => ({
      ...item,
      nickname: item.nickname || '匿名用户',
      avatar: item.avatar || 'https://picsum.photos/id/237/200/200',
      rating: item.rating || 5,
      createTime: item.createTime || new Date().toISOString()
    }))
    console.log('处理后的商品评论列表：', commendList.value)
  } catch (error) {
    console.error('获取商品评论失败：', error)
    // 显示模拟数据，提高用户体验
    commendList.value = [
      {
        id: 1,
        nickname: '测试用户1',
        avatar: 'https://picsum.photos/id/237/200/200',
        rating: 5,
        content: '商品很好，非常满意！',
        createTime: new Date().toISOString()
      },
      {
        id: 2,
        nickname: '测试用户2',
        avatar: 'https://picsum.photos/id/238/200/200',
        rating: 4,
        content: '商品不错，物流很快！',
        createTime: new Date(Date.now() - 86400000).toISOString()
      }
    ]
    commendTotal.value = commendList.value.length
  } finally {
    commendLoading.value = false
  }
}

// 提交评价
const handleSubmitComment = async () => {
  if (!product.value) {
    ElMessage.error('商品信息未加载完成')
    return
  }
  
  try {
    // 验证表单
    await commentFormRef.value.validate()
    commentSubmitting.value = true
    
    // 构造评价数据
    const commentData = {
      productId: product.value.id,
      rating: commentForm.value.rating,
      content: commentForm.value.content
    }
    
    // 调用API提交评价
    await addCommend(commentData)
    
    // 提交成功后，重置表单并刷新评论列表
    commentForm.value = {
      rating: null,
      content: ''
    }
    commentFormRef.value.resetFields()
    
    // 刷新评论列表
    commendCurrentPage.value = 1
    await fetchCommendList()
    
    ElMessage.success('评价提交成功')
  } catch (error) {
    if (error.message) {
      ElMessage.error(error.message)
    } else {
      ElMessage.error('评价提交失败：' + (error.message || '网络错误'))
      console.error('评价提交失败：', error)
    }
  } finally {
    commentSubmitting.value = false
  }
}

// 跳转到商品详情页
const toDetail = (id) => {
  // 该函数暂时未使用
}

// 处理评论分页变化
const handleCommendPageChange = (page) => {
  commendCurrentPage.value = page
  fetchCommendList()
}

// 加入购物车
const handleAddToCart = async (event) => {
  try {
    if (!product.value) {
      ElMessage.error('商品信息未加载完成')
      return
    }
    
    // 1. 获取起终点坐标
    const rect = event.target.getBoundingClientRect();
    const startX = rect.left + rect.width / 2;
    const startY = rect.top;
    
    // 获取购物车图标坐标
    // 首先查找导航菜单中的购物车元素
    let cartElement = document.querySelector('.nav-menu .cart-badge');
    if (!cartElement) {
      // 如果没找到，尝试直接查找购物车菜单项
      cartElement = document.querySelector('.nav-menu [index="/cart"]');
    }
    
    if (cartElement) {
      const cartRect = cartElement.getBoundingClientRect();
      const endX = cartRect.left + cartRect.width / 2;
      const endY = cartRect.top + cartRect.height / 2;
      
      // 2. 创建小球元素
      const ball = document.createElement('div');
      ball.className = 'fly-ball';
      ball.style.left = `${startX}px`;
      ball.style.top = `${startY}px`;
      // 设置 CSS 变量，传给样式去计算位移
      ball.style.setProperty('--tx', `${endX - startX}px`);
      ball.style.setProperty('--ty', `${endY - startY}px`);
      
      document.body.appendChild(ball);
      
      // 3. 动画结束后销毁
      ball.addEventListener('animationend', () => {
        ball.remove();
        // 购物车图标抖动效果
        if (cartElement) {
          cartElement.style.animation = 'shake 0.5s ease-in-out';
          setTimeout(() => {
            cartElement.style.animation = '';
          }, 500);
        }
      });
    }
    
    // 构造商品信息，使用从后端获取的数据
    const productInfo = {
      productId: product.value.id,
      productName: product.value.name,
      productPic: product.value.pic,
      productPrice: product.value.price,
      quantity: num.value,
      specs: selectedSpecs.value // 包含选中的规格信息
    }
    
    await addToCart(productInfo)
    ElMessage.success('加入购物车成功')
  } catch (error) {
    ElMessage.error('加入购物车失败：' + (error.message || '网络错误'))
    console.error('加入购物车失败：', error)
  }
}

// 格式化商品描述（富文本处理）
const formattedDescription = computed(() => {
  if (!product.value || !product.value.description) {
    return '<p>暂无商品详情</p>'
  }
  
  let description = product.value.description
  
  // 确保图片有合适的尺寸和样式
  description = description.replace(/<img/g, '<img style="max-width: 100%; height: auto;"')
  
  // 确保表格有合适的样式
  description = description.replace(/<table/g, '<table style="width: 100%; border-collapse: collapse; margin: 20px 0;"')
  description = description.replace(/<td/g, '<td style="border: 1px solid #ddd; padding: 8px;"')
  description = description.replace(/<th/g, '<th style="border: 1px solid #ddd; padding: 8px; background-color: #f2f2f2;"')
  
  // 确保标题有合适的样式
  description = description.replace(/<h1/g, '<h1 style="font-size: 24px; margin-top: 20px; margin-bottom: 10px;"')
  description = description.replace(/<h2/g, '<h2 style="font-size: 20px; margin-top: 18px; margin-bottom: 8px;"')
  description = description.replace(/<h3/g, '<h3 style="font-size: 18px; margin-top: 16px; margin-bottom: 6px;"')
  
  // 确保段落有合适的样式
  description = description.replace(/<p/g, '<p style="margin: 10px 0; line-height: 1.6;"')
  
  return description
})

// 页面加载时获取商品详情
onMounted(() => {
  fetchProductDetail()
})

// 获取相关商品
const fetchRelatedProducts = async () => {
  if (!product.value || !product.value.categoryId) return
  
  try {
    relatedProductsLoading.value = true
    // 获取当前商品分类下的其他商品
    const params = {
      pageNum: 1,
      pageSize: 8,
      categoryId: product.value.categoryId
    }
    const data = await getProductList(params)
    
    // 过滤掉当前商品本身
    relatedProducts.value = data.records.filter(item => item.id !== product.value.id)
  } catch (error) {
    console.error('获取相关商品失败：', error)
    // 显示模拟数据
    relatedProducts.value = [
      { id: 101, name: '相关商品1', price: 2999, pic: 'https://picsum.photos/id/239/300/300', sale: 123 },
      { id: 102, name: '相关商品2', price: 3999, pic: 'https://picsum.photos/id/240/300/300', sale: 456 },
      { id: 103, name: '相关商品3', price: 4999, pic: 'https://picsum.photos/id/241/300/300', sale: 789 },
      { id: 104, name: '相关商品4', price: 5999, pic: 'https://picsum.photos/id/242/300/300', sale: 321 }
    ]
  } finally {
    relatedProductsLoading.value = false
  }
}

// 检查商品是否已收藏
const checkProductCollect = async () => {
  if (!product.value) return
  
  try {
    const res = await checkCollect(product.value.id)
    isCollected.value = res
  } catch (error) {
    console.error('检查收藏状态失败：', error)
  }
}

// 切换收藏状态
const toggleCollect = async () => {
  if (!product.value) return
  
  collectLoading.value = true
  try {
    if (isCollected.value) {
      // 取消收藏
      await cancelCollect(product.value.id)
      isCollected.value = false
      ElMessage.success('已取消收藏')
    } else {
      // 添加收藏
      await addCollect(product.value.id)
      isCollected.value = true
      ElMessage.success('收藏成功')
    }
  } catch (error) {
    console.error('操作收藏失败：', error)
    ElMessage.error(error.response?.data?.message || '操作失败，请稍后重试')
  } finally {
    collectLoading.value = false
  }
}

// 当商品加载完成后获取评论和相关商品
watch(product, (newVal) => {
  if (newVal) {
    fetchCommendList()
    fetchRelatedProducts()
    checkProductCollect()
  }
})
</script>

<style scoped>
/* 容器限制宽度并居中 */
.product-detail-container {
  width: 1200px;
  margin: 20px auto;
  min-height: 80vh;
}

.breadcrumb-area {
  margin-bottom: 20px;
  font-size: 14px;
}

/* 主体区域背景 */
.main-product-area {
  background: #fff;
  border-radius: 8px;
  padding: 20px;
  margin-bottom: 20px;
  /* 增加轻微阴影，提升质感 */
  box-shadow: 0 4px 12px rgba(0,0,0,0.03);
}

/* 左侧画廊 */
.gallery-wrapper {
  .main-image {
    width: 100%;
    height: 450px;
    border-radius: 4px;
    border: 1px solid #f2f2f2;
    background: #fcfcfc;
    
    .image-slot {
      display: flex;
      justify-content: center;
      align-items: center;
      height: 100%;
      font-size: 40px;
      color: #ddd;
    }
  }

  .thumbnail-list {
    margin-top: 15px;
    display: flex;
    gap: 10px;
    
    .thumb-item {
      width: 80px;
      height: 80px;
      border: 2px solid transparent;
      border-radius: 4px;
      cursor: pointer;
      overflow: hidden;
      
      img {
        width: 100%;
        height: 100%;
        object-fit: cover;
      }

      &.active {
        border-color: #409eff;
      }
    }
  }
}

/* 右侧信息面板 - 核心美化部分 */
.product-info-panel {
  padding-left: 20px;

  .title {
    font-size: 24px;
    color: #303133;
    margin: 0 0 10px;
    font-weight: 700;
  }

  .subtitle {
    font-size: 14px;
    color: #909399;
    margin-bottom: 20px;
  }

  /* 价格盒子 */
  .price-box {
    background: #fdf5f5; /* 极淡的红色背景 */
    padding: 15px 20px;
    border-radius: 6px;
    margin-bottom: 25px;

    .price-row {
      display: flex;
      align-items: baseline;
      margin-bottom: 8px;
      
      .label {
        font-size: 13px;
        color: #999;
        margin-right: 15px;
      }
      .currency {
        color: #e4393c; /* 京东红 */
        font-size: 18px;
        font-weight: bold;
      }
      .amount {
        color: #e4393c;
        font-size: 36px; /* 放大价格 */
        font-weight: bold;
        margin-right: 10px;
      }
    }

    .meta-row {
      font-size: 12px;
      color: #999;
      display: flex;
      align-items: center;
      gap: 10px;
    }
  }

  /* SKU 选择器 */
  .sku-selector {
    margin-bottom: 30px;

    .sku-row {
      margin-bottom: 15px;
      display: flex;
      align-items: center;

      .sku-label {
        width: 70px;
        font-size: 13px;
        color: #666;
      }

      .sku-options {
        display: flex;
        flex-wrap: wrap;
        gap: 10px;

        .sku-item {
          padding: 8px 20px;
          border: 1px solid #eee;
          border-radius: 4px; /* 微圆角 */
          background: #f9f9f9;
          color: #333;
          cursor: pointer;
          position: relative;
          transition: all 0.2s;
          font-size: 14px;
          margin-right: 12px;
          margin-bottom: 10px;

          &:hover:not(.disabled) {
            border-color: #aaa;
            color: #000;
          }

          /* 选中状态：主题色系 */
          &.active {
            background: #fff3e6; /* 极淡橙色背景 */
            border-color: #ff6b01;
            color: #ff6b01;
            font-weight: 600;
            overflow: hidden;

            /* 右下角小三角角标 */
            .corner-mark {
              position: absolute;
              bottom: 0;
              right: 0;
              background: #ff6b01;
              color: #fff;
              font-size: 10px;
              line-height: 10px;
              padding: 1px 3px;
              border-top-left-radius: 4px;
            }
          }

          /* 缺货状态 */
          &.disabled {
            opacity: 0.5;
            cursor: not-allowed;
            background: #f5f5f5;
            border-style: dashed;
            text-decoration: line-through;
          }
        }
      }
    }
  }

  /* 按钮组 */
  .action-buttons {
    display: flex;
    gap: 15px;
    margin-bottom: 25px;
    
    .btn-buy {
      background: linear-gradient(90deg, #ff9000 0%, #ff5000 100%); /* 渐变色按钮 */
      border: none;
      font-weight: bold;
      width: 160px;
    }
    
    .btn-cart {
      background: #ffe4d0;
      border-color: #ffe4d0;
      color: #ff5000;
      font-weight: bold;
      width: 160px;
      
      &:hover {
        background: #ffd6b8;
      }
    }
    
    .btn-collect {
      background: #f0f9eb;
      border-color: #b3e19d;
      color: #67c23a;
      
      &:hover {
        background: #e1f3d8;
      }
    }
    
    .btn-collected {
      background: #fef0f0;
      border-color: #fbc4ab;
      color: #f56c6c;
      
      &:hover {
        background: #fde2e2;
      }
    }
  }

  /* 服务保障 */
  .service-guarantee {
    border-top: 1px dashed #eee;
    padding-top: 20px;
    display: flex;
    gap: 25px;

    .service-item {
      display: flex;
      align-items: center;
      font-size: 12px;
      color: #888;
      
      .el-icon {
        margin-right: 4px;
        font-size: 14px;
      }
    }
  }
}

.bottom-tabs {
  background: #fff;
  min-height: 400px;
  border-radius: 8px;
  overflow: hidden;
  box-shadow: 0 4px 12px rgba(0,0,0,0.03);
}

/* 商品评论样式 */
.comment-section {
  padding: 20px 0;
}

/* 评价表单样式 */
.comment-form-card {
  margin-bottom: 30px;
  padding: 20px;
  background-color: #fafafa;
}

.form-title {
  font-size: 16px;
  font-weight: bold;
  margin-bottom: 20px;
  text-align: left;
  color: #303133;
}

/* 评论列表样式 */
.comment-item {
  margin-bottom: 20px;
  border-bottom: 1px solid #f0f0f0;
  padding-bottom: 20px;
}

.comment-item:last-child {
  border-bottom: none;
  margin-bottom: 0;
  padding-bottom: 0;
}

.comment-header {
  display: flex;
  align-items: center;
  margin-bottom: 10px;
}

.comment-nickname {
  margin: 0 10px;
  font-weight: bold;
  color: #303133;
}

.comment-rating {
  margin: 0 10px;
  color: #f56c6c;
}

.comment-time {
  font-size: 12px;
  color: #909399;
  margin-left: auto;
}

.comment-content {
  color: #606266;
  line-height: 1.5;
  text-align: left;
}

.no-comment {
  text-align: center;
  color: #909399;
  padding: 50px 0;
}

/* 富文本内容样式 */
.product-detail-html {
  padding: 20px;
  font-size: 14px;
  line-height: 1.8;
  color: #333;
}

.product-detail-html img {
  max-width: 100%;
  height: auto;
  display: block;
  margin: 10px 0;
}

.product-detail-html table {
  width: 100%;
  border-collapse: collapse;
  margin: 20px 0;
}

.product-detail-html th,
.product-detail-html td {
  border: 1px solid #ddd;
  padding: 8px;
  text-align: left;
}

.product-detail-html th {
  background-color: #f2f2f2;
  font-weight: bold;
}

.product-detail-html h1,
.product-detail-html h2,
.product-detail-html h3 {
  margin: 20px 0 10px 0;
  font-weight: bold;
}

.product-detail-html h1 {
  font-size: 24px;
}

.product-detail-html h2 {
  font-size: 20px;
}

.product-detail-html h3 {
  font-size: 18px;
}

.product-detail-html p {
  margin: 10px 0;
}

.product-detail-html ul,
.product-detail-html ol {
  margin: 10px 0 10px 20px;
}

.product-detail-html li {
  margin: 5px 0;
}

.comment-pagination {
  display: flex;
  justify-content: center;
  margin-top: 30px;
}

/* 相关商品推荐样式 */
.related-products {
  margin-top: 40px;
  padding: 20px;
  background-color: #fff;
  border-radius: 8px;
  box-shadow: 0 4px 12px rgba(0,0,0,0.03);
}

.related-title {
  font-size: 18px;
  font-weight: bold;
  margin-bottom: 20px;
  text-align: left;
  color: #303133;
}

.product-item {
  margin-bottom: 20px;
  cursor: pointer;
  transition: all 0.3s;
}

.product-item:hover {
  transform: translateY(-3px);
  box-shadow: 0 4px 12px rgba(0,0,0,0.1);
}

.p-img {
  width: 100%;
  height: 200px;
  object-fit: cover;
}

.p-info {
  padding: 12px;
  text-align: left;
}

.p-price {
  color: #f56c6c;
  font-size: 16px;
  font-weight: bold;
}

.p-name {
  font-size: 14px;
  color: #333;
  margin: 5px 0;
  overflow: hidden;
  white-space: nowrap;
  text-overflow: ellipsis;
}

.p-sales {
  font-size: 12px;
  color: #999;
}

/* 微交互效果 */
img {
  animation: fadeIn 0.5s ease-in;
}

@keyframes fadeIn {
  from { opacity: 0; }
  to { opacity: 1; }
}

.el-button:active {
  transform: scale(0.96); /* 点击时缩小一点点 */
}

/* Tabs 样式优化 */
:deep(.el-tabs__nav-wrap) {
  padding: 0 20px;
}
:deep(.el-tabs__item) {
  font-size: 16px;
  height: 50px;
  line-height: 50px;
}
</style>