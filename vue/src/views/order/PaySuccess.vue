<template>
  <div class="pay-success-container">
    <div class="success-card animate__animated animate__zoomIn">
      <div class="icon-area">
        <el-icon class="success-icon"><CircleCheckFilled /></el-icon>
      </div>
      
      <h2 class="title">支付成功！</h2>
      <p class="sub-title">感谢您的购买，仓库正在为您火速备货</p>
      
      <div class="order-info">
        <div class="row">
          <span>订单编号：</span>
          <span class="val">{{ orderSn }}</span>
        </div>
        <div class="row">
          <span>实付金额：</span>
          <span class="price">¥{{ formattedAmount }}</span>
        </div>
      </div>
      
      <div class="btn-group">
        <el-button size="large" round @click="$router.push(`/user/order-detail/${orderId}`)">查看订单</el-button>
        <el-button type="primary" size="large" round @click="$router.push('/')">继续逛逛</el-button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { CircleCheckFilled } from '@element-plus/icons-vue'
import confetti from 'canvas-confetti'

// 从URL参数中获取订单信息
const route = useRoute()
const orderSn = ref(route.query.orderSn || '202401170001')
const orderId = ref(route.query.orderId || '1')
const totalAmount = ref(route.query.totalAmount || '8999.00')

// 格式化金额，添加千分位
const formattedAmount = computed(() => {
  const amount = parseFloat(totalAmount.value)
  return amount.toLocaleString('zh-CN', { minimumFractionDigits: 2, maximumFractionDigits: 2 })
})

// 核心：触发彩带特效
const fireConfetti = () => {
  const duration = 3 * 1000
  const end = Date.now() + duration

  // 定义一个帧动画函数
  ;(function frame() {
    // 左右两边发射
    confetti({
      particleCount: 3,
      angle: 60,
      spread: 55,
      origin: { x: 0 },
      colors: ['#409eff', '#67c23a', '#e6a23c', '#f56c6c'] // Element Plus 主题色
    })
    confetti({
      particleCount: 3,
      angle: 120,
      spread: 55,
      origin: { x: 1 },
      colors: ['#409eff', '#67c23a', '#e6a23c', '#f56c6c']
    })

    if (Date.now() < end) {
      requestAnimationFrame(frame)
    }
  })()
}

onMounted(() => {
  fireConfetti()
})
</script>

<style lang="scss" scoped>
.pay-success-container {
  height: 80vh; /* 占据大部分屏幕 */
  display: flex;
  justify-content: center;
  align-items: center;
  background: #f4f6f8;
  
  .success-card {
    background: #fff;
    width: 500px;
    padding: 60px 40px;
    border-radius: 12px;
    text-align: center;
    box-shadow: 0 10px 30px rgba(0,0,0,0.05);
    
    .icon-area {
      margin-bottom: 20px;
      .success-icon {
        font-size: 80px;
        color: #67c23a; /* 成功绿 */
        animation: scaleUp 0.5s cubic-bezier(0.175, 0.885, 0.32, 1.275);
      }
    }
    
    .title { font-size: 28px; color: #333; margin-bottom: 10px; }
    .sub-title { font-size: 14px; color: #999; margin-bottom: 40px; }
    
    .order-info {
      background: #f9f9f9;
      padding: 20px;
      border-radius: 8px;
      margin-bottom: 40px;
      text-align: left;
      
      .row {
        display: flex;
        justify-content: space-between;
        margin-bottom: 10px;
        font-size: 14px;
        color: #666;
        &:last-child { margin-bottom: 0; }
        
        .price { color: #e4393c; font-weight: bold; font-size: 16px; }
        .val { color: #333; font-weight: bold; }
      }
    }
    
    .btn-group {
      display: flex;
      justify-content: center;
      gap: 20px;
      
      .el-button { width: 140px; }
    }
  }
}

@keyframes scaleUp {
  from { transform: scale(0); opacity: 0; }
  to { transform: scale(1); opacity: 1; }
}
</style>