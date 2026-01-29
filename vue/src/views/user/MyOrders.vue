<template>
  <div class="order-list-container">
    <el-tabs v-model="activeTab" class="order-tabs" @tab-click="handleTabClick">
      <el-tab-pane label="全部订单" name="all"></el-tab-pane>
      <el-tab-pane label="待付款" name="unpaid"></el-tab-pane>
      <el-tab-pane label="待发货" name="unshipped"></el-tab-pane>
      <el-tab-pane label="待收货" name="shipped"></el-tab-pane>
      <el-tab-pane label="待评价" name="waitComment"></el-tab-pane>
      <el-tab-pane label="已完成" name="completed"></el-tab-pane>
      <el-tab-pane label="已取消" name="canceled"></el-tab-pane>
    </el-tabs>

    <div class="order-content" v-loading="loading">
      
      <div v-if="filteredOrders.length === 0" class="empty-box">
        <el-empty description="暂无相关订单" />
      </div>

      <div class="order-card" v-for="order in filteredOrders" :key="order.id">
        <div class="card-header">
          <div class="header-left">
            <span class="time">{{ order.createTime }}</span>
            <span class="order-no">订单号：{{ order.orderNo }}</span>
          </div>
          <div class="header-right">
            <span class="status-txt" :class="getStatusColor(order.status)">
              {{ order.statusText }}
            </span>
          </div>
        </div>

        <div class="card-body">
          <div class="goods-list">
            <div class="goods-item" v-for="item in order.items" :key="item.id">
              <img :src="item.pic" class="thumb" @error="handleImageError($event)" />
              <div class="info">
                <div class="name">{{ item.name }}</div>
                <div class="sku">{{ item.sku }}</div>
              </div>
              <div class="price-num">
                <div class="price">¥{{ item.price }}</div>
                <div class="num">x{{ item.count }}</div>
              </div>
            </div>
          </div>

          <div class="card-actions">
            <div class="total-price">
              <span>共{{ order.items.length }}件商品</span>
              <span>共{{ order.items.length }}件商品，实付金额：<span class="total-amount">¥{{ order.totalAmount }}</span></span>
            </div>
            <div class="btn-group">
              <el-button v-if="order.status === 0" round size="small" type="primary" @click="router.push({ path: '/pay', query: { orderSn: order.orderNo, totalAmount: order.totalAmount } })" plain>去支付</el-button>
              <el-button v-if="order.status === 2" round size="small" type="primary" @click="confirmReceiveOrder(order)">确认收货</el-button>
              <el-button round size="small" plain @click="viewOrderDetail(order)">查看详情</el-button>
              <el-button v-if="order.status === 3" round size="small" plain @click="goToComment(order)">评价晒单</el-button>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { getOrderList, confirmReceive } from '@/api/order'
import { ElMessage } from 'element-plus'

const router = useRouter()

const activeTab = ref('all')
const loading = ref(false)
const orderList = ref([])

// 获取订单状态文本映射
const getStatusText = (status) => {
  const statusMap = {
    0: '待付款',
    1: '待发货',
    2: '已发货',
    3: '待评价',
    4: '已完成',
    5: '已取消'
  }
  return statusMap[status] || '未知状态'
}

// 获取状态颜色
const getStatusColor = (status) => {
  switch (status) {
    case 0: return 'danger' // 待付款 - 红
    case 1: return 'warning' // 待发货 - 黄
    case 2: return 'primary' // 已发货 - 蓝
    case 3: return 'warning' // 待评价 - 黄
    case 4: return 'success' // 已完成 - 绿
    case 5: return 'info' // 已取消 - 灰
    default: return 'info'
  }
}

// 根据activeTab过滤订单
const filteredOrders = computed(() => {
  if (activeTab.value === 'all') {
    return orderList.value
  } else if (activeTab.value === 'unpaid') {
    return orderList.value.filter(order => order.status === 0)
  } else if (activeTab.value === 'unshipped') {
    return orderList.value.filter(order => order.status === 1)
  } else if (activeTab.value === 'shipped') {
    return orderList.value.filter(order => order.status === 2)
  } else if (activeTab.value === 'waitComment') {
    return orderList.value.filter(order => order.status === 3)
  } else if (activeTab.value === 'completed') {
    return orderList.value.filter(order => order.status === 4)
  } else if (activeTab.value === 'canceled') {
    return orderList.value.filter(order => order.status === 5)
  }
  return orderList.value
})

// 加载订单列表
const loadOrders = async () => {
  loading.value = true
  try {
    const response = await getOrderList()
    console.log('订单列表API返回数据:', response)
    
    // 转换数据格式，适配前端组件
    if (response && Array.isArray(response)) {
      orderList.value = response.map(dto => {
        // 重要：response中的每个元素是OrderDetailDTO，需要访问其order属性
        const order = dto.order;
        // 确保orderItems是数组
        const orderItems = Array.isArray(dto.orderItems) ? dto.orderItems : [];
        
        // 修复商品图片URL格式，移除多余的反引号和空格
        const fixImageUrl = (url) => {
          if (!url) return 'https://picsum.photos/80/80';
          // 移除首尾的反引号和空格
          let fixedUrl = url.replace(/^[`\s]+|[`\s]+$/g, '');
          // 如果URL包含逗号，取第一个URL
          if (fixedUrl.includes(',')) {
            fixedUrl = fixedUrl.split(',')[0].trim();
          }
          return fixedUrl;
        };
        
        // 只有当order存在时才处理
        if (!order) return null;
        
        return {
          id: order.id || Math.random().toString(36).substr(2, 9),
          // 处理下划线命名字段
          orderNo: order.order_sn || order.orderSn || '未知订单号',
          createTime: order.create_time || order.createTime || new Date().toLocaleString(),
          status: order.status !== undefined ? order.status : -1,
          statusText: getStatusText(order.status),
          // 处理金额字段
          totalAmount: order.total_amount || order.totalAmount || 0,
          // 提取收货信息
          receiverName: order.receiver_name || order.receiverName || '未知收货人',
          receiverPhone: order.receiver_phone || order.receiverPhone || '未知电话',
          receiverDetailAddress: order.receiver_detail_address || order.receiverDetailAddress || '未知地址',
          // 转换商品列表
          items: orderItems.map(item => ({
            id: item.id || Math.random().toString(36).substr(2, 9),
            // 处理商品信息
            name: item.product_name || item.productName || '未知商品',
            sku: item.product_spec || item.productSpec || '未知规格',
            price: item.product_price || item.productPrice || 0,
            count: item.product_quantity || item.productQuantity || 1,
            pic: fixImageUrl(item.product_pic || item.productPic),
            // 为评价功能准备的字段
            isCommented: false
          }))
        };
      }).filter(order => order !== null); // 过滤掉空订单
    } else {
      orderList.value = []
    }
  } catch (error) {
    console.error('获取订单列表失败:', error)
    ElMessage.error('获取订单列表失败，请稍后重试')
    orderList.value = []
  } finally {
    loading.value = false
  }
}

// 查看订单详情
const viewOrderDetail = (order) => {
  // 使用URL参数传递订单ID
  router.push(`/user/order-detail/${order.id}`)
}

// 评价晒单
const goToComment = (order) => {
  // 跳转到订单详情页进行评价
  router.push(`/user/order-detail/${order.id}`)
}

// 确认收货
const confirmReceiveOrder = async (order) => {
  try {
    await confirmReceive(order.id)
    ElMessage.success('确认收货成功')
    // 刷新订单列表
    loadOrders()
  } catch (error) {
    console.error('确认收货失败:', error)
    ElMessage.error('确认收货失败，请稍后重试')
  }
}

// 处理图片加载失败
const handleImageError = (event) => {
  event.target.src = '/default.png';
  event.target.onerror = null;
}

const handleTabClick = () => {
  loadOrders()
}

onMounted(() => {
  handleTabClick()
})
</script>

<style lang="scss" scoped>
/* 容器背景调整，为了突出卡片，背景最好是淡灰 */
.order-list-container {
  padding: 20px;
  background-color: #f5f5f5;
  min-height: 500px;
}

.order-tabs {
  margin-bottom: 20px;
  border-bottom: 1px solid #eee;
  padding-bottom: 10px;
  background-color: #fff;
  padding: 20px;
  border-radius: 8px;
  box-shadow: 0 2px 12px rgba(0,0,0,0.05);
}

/* --- 卡片核心样式 --- */
.order-card {
  background: #fff;
  border-radius: 8px; /* 圆角 */
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.06); /* 悬浮阴影 */
  margin-bottom: 20px;
  border: 1px solid #f0f0f0; /* 极淡的边框 */
  transition: all 0.3s ease;

  &:hover {
    transform: translateY(-4px); /* 鼠标悬浮上移 */
    box-shadow: 0 8px 24px rgba(0, 0, 0, 0.1); /* 加深阴影 */
  }

  /* 1. 头部 */
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 15px 20px;
    border-bottom: 1px solid #f7f7f7;
    background-color: #fff; /* 纯白背景 */
    border-radius: 8px 8px 0 0;

    .header-left {
      color: #999;
      font-size: 13px;
      .time { margin-right: 20px; }
    }

    .header-right {
      .status-txt {
        font-size: 14px;
        font-weight: 600;
        padding: 4px 12px;
        border-radius: 12px;
      }
      
      /* 状态颜色定义 */
      .status-txt.danger { 
        color: #ff4d4f; 
        background-color: rgba(255, 77, 79, 0.1);
      } /* 红 */
      .status-txt.warning { 
        color: #faad14; 
        background-color: rgba(250, 173, 20, 0.1);
      } /* 黄 */
      .status-txt.primary { 
        color: #1890ff; 
        background-color: rgba(24, 144, 255, 0.1);
      } /* 蓝 */
      .status-txt.success { 
        color: #52c41a; 
        background-color: rgba(82, 196, 26, 0.1);
      } /* 绿 */
      .status-txt.info { 
        color: #bfbfbf; 
        background-color: rgba(191, 191, 191, 0.1);
      }    /* 灰 */
    }
  }

  /* 2. 商品内容区 */
  .card-body {
    padding: 20px;
    display: block;
    
    /* 商品列表区域 */
    .goods-list {
      .goods-item {
        display: flex;
        margin-bottom: 15px;
        &:last-child { margin-bottom: 0; }

        .thumb {
          width: 80px;
          height: 80px;
          border-radius: 6px;
          overflow: hidden;
          border: 1px solid #f0f0f0;
          background: #f9f9f9;
          margin-right: 15px;
          object-fit: cover;
        }

        .info {
          flex: 1;
          .name {
            font-size: 14px;
            color: #333;
            margin-bottom: 8px;
            line-height: 1.4;
          }
          .sku {
            font-size: 12px;
            color: #999;
          }
        }

        .price-num {
          text-align: right;
          .price {
            font-size: 14px;
            color: #333;
            font-weight: 500;
          }
          .num {
            font-size: 12px;
            color: #999;
            margin-top: 4px;
          }
        }
      }
    }

    /* 3. 底部汇总与按钮 */
    .card-actions {
      padding: 15px 0;
      border-top: 1px solid #f7f7f7;
      margin-top: 15px;
      display: flex;
      justify-content: space-between; /* 两端对齐 */
      align-items: center;
      border-left: none;
      padding-left: 0;

      .total-price {
        font-size: 13px;
        color: #666;
        .total-amount {
          color: #333;
          font-size: 18px; /* 价格加大 */
          font-weight: bold;
          margin-left: 5px;
        }
      }

      .btn-group {
        display: flex;
        gap: 12px; /* 按钮间距 */
        flex-direction: row;
        align-items: center;
      }
    }
  }
}

/* 空状态样式优化 */
.empty-box {
  background-color: #fff;
  padding: 40px;
  border-radius: 8px;
  box-shadow: 0 2px 12px rgba(0,0,0,0.05);
  text-align: center;
}
</style>