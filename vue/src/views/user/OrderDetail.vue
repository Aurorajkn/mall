<template>
  <div class="order-detail-container" v-loading="loading">
    <div class="status-header">
      <div class="status-left">
        <div class="status-title">
          <el-icon :size="24" v-if="orderInfo.status === 0"><Timer /></el-icon>
          <el-icon :size="24" v-else-if="orderInfo.status === 1"><Timer /></el-icon>
          <el-icon :size="24" v-else-if="orderInfo.status === 4"><CircleCheckFilled /></el-icon>
          <span class="text">{{ orderInfo.statusText }}</span>
        </div>
        <div class="status-desc" v-if="orderInfo.status === 0">
          请在 <span class="time">{{ minutes }}分{{ seconds }}秒</span> 内付款，超时订单自动关闭
        </div>
        <div class="actions">
          <el-button v-if="orderInfo.status === 0" type="danger" round @click="router.push('/pay')">立即付款</el-button>
          <el-button v-if="orderInfo.status === 2" type="primary" round>确认收货</el-button>
          <el-button round>取消订单</el-button>
          <el-button round plain>联系客服</el-button>
        </div>
      </div>
      
      <div class="status-steps">
        <el-steps :active="currentStep" align-center finish-status="success">
          <el-step title="提交订单" :description="orderInfo.createTime" />
          <el-step title="付款成功" />
          <el-step title="商家发货" />
          <el-step title="交易完成" />
        </el-steps>
      </div>
    </div>

    <div class="info-grid">
      <div class="info-card">
        <div class="card-title"><el-icon><LocationInformation /></el-icon> 收货信息</div>
        <div class="content">
          <div class="row"><strong>收货人：</strong> {{ orderInfo.receiverName }}</div>
          <div class="row"><strong>手机号：</strong> {{ orderInfo.receiverPhone }}</div>
          <div class="row"><strong>地址：</strong> {{ orderInfo.receiverAddress }}</div>
        </div>
      </div>
      
      <div class="info-card">
        <div class="card-title"><el-icon><Van /></el-icon> 配送信息</div>
        <div class="content">
          <div class="row"><strong>配送方式：</strong> 顺丰速运</div>
          <div class="row"><strong>运单号：</strong> SF1234567890 <el-link type="primary" :underline="false" style="font-size:12px;margin-left:5px">复制</el-link></div>
          <div class="row"><strong>配送时间：</strong> 工作日、双休日与节假日均可送货</div>
        </div>
      </div>

      <div class="info-card">
        <div class="card-title"><el-icon><Document /></el-icon> 订单信息</div>
        <div class="content">
          <div class="row"><strong>订单编号：</strong> {{ orderInfo.orderNo }}</div>
          <div class="row"><strong>创建时间：</strong> {{ orderInfo.createTime }}</div>
          <div class="row" v-if="orderInfo.payTime"><strong>支付时间：</strong> {{ orderInfo.payTime }}</div>
          <div class="row"><strong>支付方式：</strong> {{ orderInfo.payType || '在线支付' }}</div>
        </div>
      </div>
    </div>

    <div class="goods-section">
      <el-table :data="orderInfo.items" style="width: 100%" :header-cell-style="{background:'#f5f7fa',color:'#606266'}">
        <el-table-column label="商品信息" width="400">
          <template #default="{ row }">
            <div class="goods-box">
              <img :src="row.pic" class="thumb" @click="goToProductDetail(row.id)" />
              <div class="info">
                <div class="name">{{ row.name }}</div>
                <div class="sku">{{ row.sku || '未知规格' }}</div>
                <el-button v-if="orderInfo.status === 3 && !row.isCommented" type="primary" size="small" @click="showCommentForm(row)">评价商品</el-button>
                <span v-else-if="row.isCommented" class="commented-tag">已评价</span>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="商品编号" prop="id" width="120" />
        <el-table-column label="单价" align="center">
          <template #default="{ row }">¥{{ row.price }}</template>
        </el-table-column>
        <el-table-column label="数量" prop="count" align="center" />
        <el-table-column label="小计" align="right">
          <template #default="{ row }">
            <span style="color: #e4393c; font-weight: bold;">¥{{ row.price * row.count }}</span>
          </template>
        </el-table-column>
      </el-table>
      
      <div class="total-bar">
        <div class="money-row"><span>商品总额：</span> ¥{{ orderInfo.totalAmount }}</div>
        <div class="money-row"><span>运费：</span> + ¥0.00</div>
        <div class="money-row"><span>优惠券：</span> - ¥{{ orderInfo.discount || 0 }}</div>
        <div class="final-price">
          实付款：<em>¥{{ orderInfo.realAmount }}</em>
        </div>
      </div>
    </div>

    <!-- 评价表单 -->
    <el-dialog
      v-model="commentDialogVisible"
      title="评价商品"
      width="500px"
    >
      <el-form :model="commentForm" :rules="commentRules" ref="commentFormRef" label-width="80px">
        <el-form-item label="商品名称">
          <el-input v-model="commentForm.productName" disabled />
        </el-form-item>
        <el-form-item label="评分" prop="rating">
          <el-rate v-model="commentForm.rating" :max="5" show-score />
        </el-form-item>
        <el-form-item label="评价内容" prop="content">
          <el-input 
            v-model="commentForm.content" 
            type="textarea" 
            :rows="4" 
            placeholder="请输入评价内容..."
          />
        </el-form-item>
        <el-form-item label="上传图片">
          <el-upload
            class="avatar-uploader"
            action="#"
            :auto-upload="false"
            :on-change="handleImageChange"
            :show-file-list="true"
            :limit="5"
          >
            <el-button size="small" type="primary">点击上传</el-button>
          </el-upload>
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="commentDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleSubmitComment" :loading="commentSubmitting">提交评价</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, computed, onUnmounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { Timer, CircleCheckFilled, LocationInformation, Van, Document } from '@element-plus/icons-vue'
import { ElMessage, ElLoading } from 'element-plus'
import { addCommend } from '@/api/commend'
import { getOrderDetail } from '@/api/order'

const route = useRoute()
const router = useRouter()
const loading = ref(true)

// 倒计时相关
const totalSeconds = ref(30 * 60) // 30分钟
const minutes = ref(Math.floor(totalSeconds.value / 60))
const seconds = ref(totalSeconds.value % 60)
let countdownTimer = null

// 计算剩余时间
const calculateRemainingTime = (createTime) => {
  // 订单创建时间
  const orderCreateTime = new Date(createTime).getTime()
  // 30分钟超时时间（毫秒）
  const timeout = 30 * 60 * 1000
  // 当前时间
  const now = new Date().getTime()
  // 计算剩余时间（秒）
  const remaining = Math.max(0, Math.floor((orderCreateTime + timeout - now) / 1000))
  
  totalSeconds.value = remaining
  minutes.value = Math.floor(totalSeconds.value / 60)
  seconds.value = totalSeconds.value % 60
  
  return remaining > 0
}

// 启动倒计时
const startCountdown = () => {
  if (orderInfo.value.status === 0 && orderInfo.value.createTime) {
    // 计算剩余时间
    const hasTimeLeft = calculateRemainingTime(orderInfo.value.createTime)
    
    if (hasTimeLeft) {
      countdownTimer = setInterval(() => {
        if (totalSeconds.value > 0) {
          totalSeconds.value--
          minutes.value = Math.floor(totalSeconds.value / 60)
          seconds.value = totalSeconds.value % 60
        } else {
          // 倒计时结束，清除定时器
          clearInterval(countdownTimer)
          // 可以在这里添加超时处理逻辑，比如重新加载订单状态
          ElMessage.warning('订单已超时，正在刷新订单状态...')
          loadOrderDetail()
        }
      }, 1000)
    } else {
      // 已经超时
      ElMessage.warning('订单已超时')
      loadOrderDetail()
    }
  }
}

// 订单详情数据
const orderInfo = ref({
  id: 1,
  orderNo: '',
  status: 0,
  statusText: '',
  createTime: '',
  receiverName: '',
  receiverPhone: '',
  receiverAddress: '',
  totalAmount: 0,
  discount: 0,
  realAmount: 0,
  items: []
})

// 评价对话框相关数据
const commentDialogVisible = ref(false)
const commentFormRef = ref()
const commentSubmitting = ref(false)
const currentCommentItem = ref(null)
const commentForm = ref({
  productId: null,
  productName: '',
  rating: null,
  content: ''
})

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

// 计算当前步骤条的位置
const currentStep = computed(() => {
  // 简单的映射逻辑
  const map = { 0: 0, 1: 1, 2: 2, 3: 3, 4: 3, 5: 0 }
  return map[orderInfo.value.status] || 0
})

// 获取订单状态文本
const getStatusText = (status) => {
  switch (status) {
    case 0: return '待付款'
    case 1: return '待发货'
    case 2: return '已发货'
    case 3: return '待评价'
    case 4: return '已完成'
    case 5: return '已取消'
    default: return '未知状态'
  }
}

// 显示评价表单
const showCommentForm = (item) => {
  currentCommentItem.value = item
  commentForm.value = {
    productId: item.id,
    productName: item.name,
    rating: null,
    content: ''
  }
  commentDialogVisible.value = true
}

// 处理图片上传
const handleImageChange = (file, fileList) => {
  // 这里可以处理图片上传逻辑，实际项目中应该调用上传API
  console.log('上传的图片:', fileList)
}

// 提交评价
const handleSubmitComment = async () => {
  if (!currentCommentItem.value) {
    ElMessage.error('评价商品不能为空')
    return
  }
  
  try {
    // 验证表单
    await commentFormRef.value.validate()
    commentSubmitting.value = true
    
    // 构造评价数据
    const commentData = {
      productId: commentForm.value.productId,
      rating: commentForm.value.rating,
      content: commentForm.value.content,
      // 实际项目中应该添加用户ID，这里从登录状态获取
      userId: 1 // 模拟用户ID
    }
    
    // 调用API提交评价
    await addCommend(commentData)
    
    // 提交成功后，更新商品的评价状态
    currentCommentItem.value.isCommented = true
    
    // 关闭评价对话框
    commentDialogVisible.value = false
    
    ElMessage.success('评价提交成功')
  } catch (error) {
    ElMessage.error('评价提交失败：' + (error.response?.data?.message || error.message || '网络错误'))
    console.error('评价提交失败：', error)
  } finally {
    commentSubmitting.value = false
  }
}

// 跳转到商品详情
const goToProductDetail = (productId) => {
  router.push(`/product/${productId}`)
}

// 加载订单详情
const loadOrderDetail = async () => {
  const orderId = route.params.id
  if (!orderId) {
    ElMessage.error('订单ID不能为空')
    router.push('/user/orders')
    return
  }
  
  loading.value = true
  
  try {
    // 调用API获取订单详情
    const orderDetail = await getOrderDetail(orderId)
    
    // 转换数据格式，适配新的模板
    orderInfo.value = {
      id: orderDetail.order.id,
      orderNo: orderDetail.order.orderSn,
      status: orderDetail.order.status,
      statusText: getStatusText(orderDetail.order.status),
      createTime: new Date(orderDetail.order.createTime).toLocaleString('zh-CN'),
      receiverName: orderDetail.order.receiverName,
      receiverPhone: orderDetail.order.receiverPhone,
      receiverAddress: orderDetail.order.receiverDetailAddress,
      totalAmount: orderDetail.order.totalAmount,
      discount: 0,
      realAmount: orderDetail.order.payAmount,
      items: orderDetail.orderItems.map(item => ({
        ...item,
        id: item.productId,
        name: item.productName,
        price: item.productPrice,
        count: item.productQuantity,
        pic: item.productPic,
        isCommented: false
      }))
    }
  } catch (error) {
    ElMessage.error('获取订单详情失败：' + (error.response?.data?.message || error.message || '网络错误'))
    console.error('获取订单详情失败：', error)
    router.push('/user/orders')
  } finally {
    loading.value = false
    // 订单加载完成后启动倒计时（如果是待付款状态）
    startCountdown()
  }
}

// 生命周期钩子
onMounted(() => {
  loadOrderDetail()
})

onUnmounted(() => {
  // 组件卸载时清除定时器，避免内存泄漏
  if (countdownTimer) {
    clearInterval(countdownTimer)
  }
})
</script>

<style lang="scss" scoped>
.order-detail-container {
  padding: 20px;
  background-color: #f5f7fa;
  min-height: 100vh;
  width: 100%;
}

/* 1. 顶部状态栏 */
.status-header {
  background: #fff;
  padding: 30px 40px;
  border-radius: 8px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  box-shadow: 0 2px 12px rgba(0,0,0,0.03);
  margin-bottom: 20px;
  
  .status-left {
    .status-title {
      display: flex;
      align-items: center;
      gap: 10px;
      margin-bottom: 10px;
      
      .el-icon { color: #e4393c; }
      .text { font-size: 22px; font-weight: bold; color: #333; }
    }
    
    .status-desc {
      color: #666;
      font-size: 14px;
      margin-bottom: 20px;
      .time { color: #e4393c; font-weight: bold; }
    }
    
    .actions {
      display: flex;
      gap: 10px;
    }
  }
  
  .status-steps {
    width: 500px;
  }
}

/* 2. 信息概览网格 */
.info-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 20px;
  margin-bottom: 20px;
  
  .info-card {
    background: #fff;
    padding: 20px;
    border-radius: 8px;
    box-shadow: 0 2px 12px rgba(0,0,0,0.03);
    
    .card-title {
      font-size: 15px;
      font-weight: bold;
      color: #333;
      margin-bottom: 15px;
      display: flex;
      align-items: center;
      gap: 6px;
      border-bottom: 1px solid #eee;
      padding-bottom: 10px;
    }
    
    .content {
      font-size: 13px;
      color: #666;
      line-height: 1.8;
      
      .row { margin-bottom: 5px; }
      strong { color: #333; font-weight: normal; }
    }
  }
}

/* 3. 商品清单 & 结算 */
.goods-section {
  background: #fff;
  padding: 20px;
  border-radius: 8px;
  box-shadow: 0 2px 12px rgba(0,0,0,0.03);
  
  .goods-box {
    display: flex;
    align-items: center;
    gap: 15px;
    
    .thumb {
      width: 60px;
      height: 60px;
      border: 1px solid #eee;
      border-radius: 4px;
      cursor: pointer;
    }
    .info {
      .name { font-size: 13px; color: #333; margin-bottom: 5px; }
      .sku { font-size: 12px; color: #999; margin-bottom: 10px; }
    }
  }
  
  .total-bar {
    margin-top: 30px;
    display: flex;
    flex-direction: column;
    align-items: flex-end;
    border-top: 1px solid #eee;
    padding-top: 20px;
    
    .money-row {
      margin-bottom: 10px;
      font-size: 13px;
      color: #666;
      span { display: inline-block; width: 100px; text-align: right; margin-right: 10px; }
    }
    
    .final-price {
      font-size: 14px;
      color: #333;
      margin-top: 10px;
      background: #fdfdfd;
      padding: 15px 30px;
      border-radius: 4px;
      border: 1px solid #eee;
      
      em {
        color: #e4393c;
        font-size: 24px;
        font-weight: bold;
        font-style: normal;
        margin-left: 10px;
      }
    }
  }
}

.commented-tag {
  color: #909399;
  font-size: 14px;
  padding: 4px 12px;
  border: 1px solid #dcdfe6;
  border-radius: 12px;
}
</style>