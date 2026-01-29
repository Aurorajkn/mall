<template>
  <div class="payment-container">
    <div class="page-header">订单支付</div>
    
    <el-card shadow="never" class="order-info">
      <div class="section-title">订单信息</div>
      <div class="info-item">
        <span class="label">订单编号：</span>
        <span class="value">{{ order.orderNo }}</span>
      </div>
      <div class="info-item">
        <span class="label">创建时间：</span>
        <span class="value">{{ order.date }}</span>
      </div>
      <div class="info-item">
        <span class="label">订单状态：</span>
        <span class="value">{{ orderStatusText }}</span>
      </div>
    </el-card>
    
    <el-card shadow="never" class="payment-info">
      <div class="section-title">支付信息</div>
      <div class="amount-box">
        <span class="amount-label">需支付金额：</span>
        <span class="amount-value">¥ {{ order.total }}</span>
      </div>
      
      <div class="payment-methods">
        <h4>选择支付方式</h4>
        <el-radio-group v-model="selectedMethod">
          <el-radio label="alipay" class="method-item">
            <div class="method-icon alipay"></div>
            <div class="method-name">支付宝</div>
          </el-radio>
          <el-radio label="wechat" class="method-item">
            <div class="method-icon wechat"></div>
            <div class="method-name">微信支付</div>
          </el-radio>
        </el-radio-group>
      </div>
      
      <div class="action-box">
        <el-button type="primary" size="large" class="pay-btn" :loading="loading" @click="handlePayment">立即支付</el-button>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { useRouter, useRoute } from 'vue-router'
import { mockPaymentSuccess } from '@/api/payment'

const router = useRouter()
const route = useRoute()
const order = ref({
  orderNo: '',
  date: '',
  status: 0,
  total: 0
})
const selectedMethod = ref('alipay')
const loading = ref(false)

// 订单状态文本
const orderStatusText = computed(() => {
  switch (order.value.status) {
    case 0: return '待付款'
    case 1: return '待发货'
    case 2: return '已发货'
    case 3: return '待评价'
    case 4: return '已完成'
    case 5: return '已取消'
    default: return '未知状态'
  }
})

// 处理支付
const handlePayment = async () => {
  loading.value = true
  try {
    // 调用模拟支付成功API
    await mockPaymentSuccess(order.value.orderNo)
    ElMessage.success('支付成功！')
    // 跳转到订单详情或订单列表
    router.push('/user/orders')
  } catch (error) {
    ElMessage.error('支付失败：' + (error.message || '网络错误'))
    console.error('支付失败：', error)
  } finally {
    loading.value = false
  }
}

// 从路由参数获取订单信息
onMounted(() => {
  // 实际项目中应该从后端API获取订单详情
  const orderInfo = sessionStorage.getItem('paymentOrder')
  if (orderInfo) {
    // 直接赋值，因为字段名已经匹配
    order.value = JSON.parse(orderInfo)
    sessionStorage.removeItem('paymentOrder')
  } else {
    // 如果没有订单信息，返回订单列表
    router.push('/user/orders')
  }
})
</script>

<style scoped>
.payment-container {
  width: 100%;
  max-width: 1200px;
  margin: 20px auto;
  padding: 0 20px;
  box-sizing: border-box;
}

.page-header {
  font-size: 24px;
  font-weight: bold;
  margin-bottom: 20px;
  text-align: left;
}

.order-info,
.payment-info {
  margin-bottom: 20px;
  text-align: left;
}

.section-title {
  font-size: 16px;
  font-weight: bold;
  margin-bottom: 15px;
  text-align: left;
  padding-bottom: 10px;
  border-bottom: 1px solid #ebeef5;
}

.info-item {
  display: flex;
  margin-bottom: 10px;
}

.label {
  width: 100px;
  color: #606266;
}

.amount-box {
  margin-bottom: 30px;
  text-align: center;
}

.amount-label {
  font-size: 16px;
  color: #606266;
}

.amount-value {
  font-size: 36px;
  color: #f56c6c;
  font-weight: bold;
  margin-left: 10px;
}

.payment-methods {
  margin-bottom: 30px;
  text-align: left;
}

.payment-methods h4 {
  margin-bottom: 15px;
  font-size: 14px;
}

.method-item {
  display: flex;
  align-items: center;
  margin-right: 30px;
  padding: 15px;
  border: 1px solid #ebeef5;
  border-radius: 4px;
  transition: all 0.3s;
}

.method-item:hover {
  border-color: #409eff;
}

.method-icon {
  width: 32px;
  height: 32px;
  margin-right: 10px;
  background-size: contain;
  background-repeat: no-repeat;
}

.method-name {
  font-size: 16px;
}

.action-box {
  text-align: center;
  padding: 20px 0;
}

.pay-btn {
  padding: 0 60px;
  font-size: 18px;
}
</style>
