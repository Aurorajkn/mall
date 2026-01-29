<template>
  <div class="collect-container">
    <h2 class="page-title">我的收藏</h2>
    
    <el-card shadow="hover" v-for="item in collectList" :key="item.id" class="collect-card">
      <div class="collect-item" @click="toDetail(item.productId)">
        <el-image :src="item.pic" class="p-img" lazy fit="cover"></el-image>
        <div class="p-info">
          <div class="p-name">{{ item.name }}</div>
          <div class="p-price">¥{{ item.price }}</div>
          <div class="p-sales">月销 {{ item.sale }}+</div>
        </div>
        <div class="p-action">
          <el-button type="danger" size="small" @click.stop="handleRemove(item.productId)">取消收藏</el-button>
        </div>
      </div>
    </el-card>
    
    <div v-if="collectList.length === 0" class="empty-state">
      <el-empty description="暂无收藏商品" />
    </div>
    
    <div class="pagination" v-if="total > 0">
      <el-pagination
        background
        layout="prev, pager, next, total"
        :total="total"
        :page-size="pageSize"
        :current-page="currentPage"
        @current-change="handlePageChange"
      />
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getCollectList, cancelCollect } from '@/api/collect'
import { useRouter } from 'vue-router'

const router = useRouter()
const collectList = ref([])
const total = ref(0)
const currentPage = ref(1)
const pageSize = ref(12)
const loading = ref(false)

// 获取收藏列表
const fetchCollectList = async () => {
  loading.value = true
  try {
    const params = {
      pageNum: currentPage.value,
      pageSize: pageSize.value
    }
    const res = await getCollectList(params)
    collectList.value = res.records
    total.value = res.total
  } catch (error) {
    ElMessage.error('获取收藏列表失败：' + (error.message || '网络错误'))
    console.error('获取收藏列表失败：', error)
    // 使用模拟数据
    collectList.value = [
      {
        id: 1,
        productId: 1,
        name: '极简无线耳机 Noise Cancel Gen 2',
        pic: 'https://aurorajkn.oss-cn-chengdu.aliyuncs.com/mall-product/%E6%9E%81%E7%AE%80%E6%97%A0%E7%BA%BF%E8%80%B3%E6%9C%BA%20Noise%20Cancel%20Gen%202.png',
        price: 1299,
        sale: 500
      },
      {
        id: 2,
        productId: 2,
        name: '智能运动手表 Pro',
        pic: 'https://aurorajkn.oss-cn-chengdu.aliyuncs.com/mall-product/%E7%94%9F%E6%88%90%E5%9B%BE%E7%89%87%20%284%29.png',
        price: 899,
        sale: 300
      }
    ]
    total.value = collectList.value.length
  } finally {
    loading.value = false
  }
}

// 取消收藏
const handleRemove = async (productId) => {
  try {
    await cancelCollect(productId)
    // 从列表中移除
    collectList.value = collectList.value.filter(item => item.productId !== productId)
    total.value--
    ElMessage.success('取消收藏成功')
  } catch (error) {
    ElMessage.error('取消收藏失败：' + (error.message || '网络错误'))
    console.error('取消收藏失败：', error)
  }
}

// 跳转到商品详情
const toDetail = (productId) => {
  router.push(`/product/${productId}`)
}

// 分页变化
const handlePageChange = (page) => {
  currentPage.value = page
  fetchCollectList()
}

// 页面加载时获取收藏列表
onMounted(() => {
  fetchCollectList()
})
</script>

<style scoped>
.collect-container {
  padding: 20px 0;
  text-align: left;
}

.page-title {
  font-size: 20px;
  margin-top: 0;
  margin-bottom: 20px;
}

.collect-card {
  margin-bottom: 20px;
}

.collect-item {
  display: flex;
  align-items: center;
  padding: 10px 0;
}

.p-img {
  width: 100px;
  height: 100px;
  margin-right: 20px;
  border-radius: 4px;
}

.p-info {
  flex: 1;
  min-width: 0;
}

.p-name {
  font-size: 16px;
  margin-bottom: 10px;
  cursor: pointer;
  color: #333;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.p-name:hover {
  color: #409EFF;
}

.p-price {
  color: #f56c6c;
  font-weight: bold;
  margin-bottom: 5px;
}

.p-sales {
  font-size: 12px;
  color: #999;
}

.p-action {
  margin-left: 20px;
}

.empty-state {
  padding: 50px 0;
  text-align: center;
}

.pagination {
  display: flex;
  justify-content: center;
  margin-top: 30px;
}
</style>