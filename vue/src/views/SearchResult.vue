<template>
  <div class="search-container">
    <el-breadcrumb separator="/" class="breadcrumb">
      <el-breadcrumb-item :to="{ path: '/' }">首页</el-breadcrumb-item>
      <el-breadcrumb-item>搜索结果</el-breadcrumb-item>
    </el-breadcrumb>

    <div class="search-bar">
      <el-input
        v-model="searchKeyword"
        placeholder="搜索商品..."
        prefix-icon="Search"
        class="search-input"
        @keyup.enter="doSearch"
      >
        <template #append>
          <el-button type="primary" @click="doSearch">搜索</el-button>
        </template>
      </el-input>
      <div class="search-tips" v-if="searchKeyword">
        搜索关键词：<span class="keyword">{{ searchKeyword }}</span>
        <el-button type="text" size="small" @click="clearSearch">清除</el-button>
      </div>
    </div>

    <el-container class="result-container">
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
                <el-card shadow="hover" :body-style="{ padding: '0px' }" class="product-item" @click="toDetail(item.id)">
                  <el-image :src="item.pic" class="p-img" lazy fit="cover"></el-image>
                  <div class="p-info">
                    <div class="p-price">¥ {{ item.price }}</div>
                    <div class="p-name" v-html="item.name"></div>
                    <div class="p-sales">月销 {{ item.sale }}+</div>
                  </div>
                </el-card>
              </el-col>
            </el-row>
          </template>
        </el-skeleton>

        <div v-if="productList.length === 0 && !loading" class="empty-state">
          <el-empty description="暂无搜索结果" />
        </div>

        <div class="pagination-box" v-if="total > 0">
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
import { ref, onMounted, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { getProductList } from '@/api/goods'

const router = useRouter()
const route = useRoute()
const loading = ref(false)
const sortType = ref('default')
const total = ref(0)
const currentPage = ref(1)
const pageSize = ref(12)
const searchKeyword = ref('')
const productList = ref([])

// 获取商品列表数据
const fetchProductList = async () => {
  try {
    loading.value = true
    const params = {
      pageNum: currentPage.value,
      pageSize: pageSize.value,
      sort: sortType.value
    }
    
    // 添加搜索关键词
    if (searchKeyword.value.trim()) {
      params.keyword = searchKeyword.value.trim()
    }
    
    // 添加分类ID（如果有）
    if (route.query.categoryId) {
      params.categoryId = Number(route.query.categoryId)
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

// 执行搜索
const doSearch = () => {
  currentPage.value = 1
  fetchProductList()
  
  // 更新URL参数，方便用户分享或刷新页面
  if (searchKeyword.value.trim()) {
    router.replace({ path: '/search', query: { q: searchKeyword.value.trim() } })
  } else {
    router.replace({ path: '/search' })
  }
}

// 清除搜索
const clearSearch = () => {
  searchKeyword.value = ''
  currentPage.value = 1
  fetchProductList()
  router.replace({ path: '/search' })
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

// 监听路由参数变化，用于从其他页面跳转过来时的搜索
watch(
  () => [route.query.q, route.query.keyword, route.query.categoryId],
  ([newQ, newKeyword, newCategoryId]) => {
    // 优先级：q参数 > keyword参数
    if (newQ) {
      searchKeyword.value = newQ
    } else if (newKeyword) {
      searchKeyword.value = newKeyword
    }
    currentPage.value = 1
    fetchProductList()
  },
  { immediate: true, deep: true }
)


</script>

<style scoped>
.search-container {
  width: 100%;
  max-width: 100%;
  margin: 20px 0;
  padding: 0 20px;
  box-sizing: border-box;
}

.breadcrumb {
  margin-bottom: 20px;
  text-align: left;
}

.search-bar {
  background: #fff;
  padding: 20px;
  border-radius: 4px;
  margin-bottom: 20px;
  text-align: center;
}

.search-input {
  width: 600px;
  height: 50px;
  font-size: 16px;
  margin-bottom: 10px;
}

.search-tips {
  font-size: 14px;
  color: #606266;
}

.keyword {
  color: #409EFF;
  font-weight: bold;
}

.result-container {
  background: #fff;
  border-radius: 4px;
  overflow: hidden;
}

.list-main {
  padding: 20px;
}

.sort-bar {
  background: #f5f7fa;
  padding: 15px;
  margin-bottom: 20px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  border-radius: 4px;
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
  font-size: 18px;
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

.pagination-box {
  display: flex;
  justify-content: center;
  margin-top: 30px;
}

.empty-state {
  padding: 50px 0;
  text-align: center;
}
</style>