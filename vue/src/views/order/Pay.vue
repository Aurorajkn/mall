<template>
  <div class="pay-container">
    <div class="pay-header">
      <div class="status-icon">
        <el-icon><CircleCheckFilled /></el-icon>
      </div>
      <div class="status-text">
        <div class="title">订单提交成功！去付款咯～</div>
        <div class="sub">请在 <span class="time">{{ minutes }}分{{ seconds }}秒</span> 内完成支付，超时后将取消订单</div>
        <div class="order-info">
          <span>订单号：{{ orderSn }}</span>
          <span class="amount">应付金额：<em>¥{{ totalAmount }}</em></span>
        </div>
      </div>
    </div>

    <div class="pay-body">
      <div class="tab-header">
        <span class="active">微信支付</span>
        <span>支付宝</span>
        <span>银联支付</span>
      </div>
      
      <div class="qr-box">
        <div class="qr-img-wrapper">
          <img src="https://img.qrcode.com/qrcode.png" alt="扫码支付" class="qr-img"/>
          <div class="logo-icon">
            <el-icon size="30" color="#09bb07"><ChatDotRound /></el-icon>
          </div>
        </div>
        <div class="tips">
          <p>请使用 <strong>微信</strong> 扫一扫</p>
          <p>二维码有效时长为2小时</p>
        </div>
      </div>

      <div class="btn-area">
        <el-button size="large" type="primary" @click="handleMockPay">模拟：我已完成支付</el-button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import { CircleCheckFilled, ChatDotRound } from '@element-plus/icons-vue'
import { mockPaymentSuccess } from '@/api/payment'
import { ElMessage, ElLoading } from 'element-plus'
import { useRouter, useRoute } from 'vue-router'

const router = useRouter()
// 订单编号和总金额，从URL查询参数中获取
const route = useRoute()
const orderSn = ref(route.query.orderSn || '2024011612345678')
const totalAmount = ref(route.query.totalAmount || '8999.00')

// 倒计时相关
const totalSeconds = ref(30 * 60) // 30分钟
const minutes = ref(Math.floor(totalSeconds.value / 60))
const seconds = ref(totalSeconds.value % 60)
let countdownTimer = null

// 计算剩余时间
const calculateRemainingTime = (createTime) => {
  if (createTime) {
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
  return true // 如果没有创建时间，使用默认的30分钟
}

// 启动倒计时
const startCountdown = () => {
  // 从URL参数中获取订单创建时间
  const createTime = route.query.createTime
  // 计算剩余时间
  const hasTimeLeft = calculateRemainingTime(createTime)
  
  if (hasTimeLeft) {
    countdownTimer = setInterval(() => {
      if (totalSeconds.value > 0) {
        totalSeconds.value--
        minutes.value = Math.floor(totalSeconds.value / 60)
        seconds.value = totalSeconds.value % 60
      } else {
        // 倒计时结束，清除定时器
        clearInterval(countdownTimer)
        // 可以在这里添加超时处理逻辑，比如跳转到订单列表页
        ElMessage.warning('订单已超时，请重新下单')
        router.push('/user/orders')
      }
    }, 1000)
  } else {
    // 已经超时
    ElMessage.warning('订单已超时，请重新下单')
    router.push('/user/orders')
  }
}

// 生命周期钩子
onMounted(() => {
  // 组件挂载时启动倒计时
  startCountdown()
})

onUnmounted(() => {
  // 组件卸载时清除定时器，避免内存泄漏
  if (countdownTimer) {
    clearInterval(countdownTimer)
  }
})

// 模拟支付
const handleMockPay = async () => {
  const loading = ElLoading.service({
    lock: true,
    text: '支付中...',
    background: 'rgba(0, 0, 0, 0.7)'
  })
  
  try {
    // 调用模拟支付API
    await mockPaymentSuccess(orderSn.value)
    
    // 支付成功提示
    ElMessage.success('支付成功')
    
    // 支付成功后跳转到支付成功页面，使用replace防止用户通过后退按钮回到支付页面
    setTimeout(() => {
      // 从URL中获取orderId，如果没有则使用默认值
      const orderId = route.query.orderId || '1'
      router.replace(`/pay/success?orderSn=${orderSn.value}&orderId=${orderId}&totalAmount=${totalAmount.value}`)
    }, 1500)
  } catch (error) {
    // 处理订单不存在的情况
    if (error.response?.data?.message?.includes('订单不存在')) {
      ElMessage.warning('测试环境：当前订单编号不存在，模拟支付成功')
      // 模拟支付成功，跳转到支付成功页面，使用replace防止用户通过后退按钮回到支付页面
      setTimeout(() => {
        router.replace('/pay/success')
      }, 1500)
    } else {
      ElMessage.error('支付失败：' + (error.response?.data?.message || error.message || '网络错误'))
      console.error('支付失败：', error)
    }
  } finally {
    loading.close()
  }
}
</script>

<style lang="scss" scoped>
.pay-container {
  width: 1200px;
  margin: 30px auto;
}

.pay-header {
  background: #fff;
  padding: 40px;
  display: flex;
  align-items: flex-start;
  gap: 20px;
  border-radius: 4px;
  margin-bottom: 20px;

  .status-icon {
    font-size: 50px;
    color: #67c23a;
  }
  
  .status-text {
    flex: 1;
    .title { font-size: 20px; color: #333; margin-bottom: 10px; font-weight: bold; }
    .sub { font-size: 14px; color: #666; margin-bottom: 20px; .time { color: #e4393c; } }
    
    .order-info {
      font-size: 14px;
      color: #999;
      display: flex;
      justify-content: space-between;
      align-items: center;
      
      .amount em {
        color: #e4393c;
        font-size: 20px;
        font-style: normal;
        font-weight: bold;
      }
    }
  }
}

.pay-body {
  background: #fff;
  padding: 40px;
  min-height: 500px;
  border-radius: 4px;
  
  .tab-header {
    border-bottom: 2px solid #eee;
    margin-bottom: 40px;
    span {
      display: inline-block;
      padding: 0 30px 15px;
      font-size: 16px;
      cursor: pointer;
      border-bottom: 2px solid transparent;
      margin-bottom: -2px;
      
      &.active {
        color: #409eff;
        border-bottom-color: #409eff;
        font-weight: bold;
      }
    }
  }

  .qr-box {
    text-align: center;
    
    .qr-img-wrapper {
      width: 200px;
      height: 200px;
      border: 1px solid #ddd;
      padding: 10px;
      margin: 0 auto 20px;
      position: relative;
      background: #fff;
      
      .qr-img { width: 100%; height: 100%; }
      /* 模拟二维码中间的小图标 */
      .logo-icon {
        position: absolute;
        top: 50%;
        left: 50%;
        transform: translate(-50%, -50%);
        background: #fff;
        padding: 5px;
        border-radius: 4px;
      }
    }
    
    .tips {
      font-size: 14px;
      color: #666;
      strong { color: #333; }
    }
  }
  
  .btn-area {
    margin-top: 40px;
    text-align: center;
  }
}
</style>