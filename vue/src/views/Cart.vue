<template>
  <div class="cart-container">
    <div class="cart-header">
      <div class="step-wrapper">
        <el-steps :active="0" finish-status="success" align-center>
          <el-step title="我的购物车" icon="ShoppingCart" />
          <el-step title="填写订单" icon="Edit" />
          <el-step title="完成支付" icon="Wallet" />
        </el-steps>
      </div>
    </div>

    <div class="cart-body">
      <div v-if="cartList.length === 0" class="empty-state">
        <div class="empty-content animate__animated animate__fadeInUp">
          <el-empty
            :image-size="200"
            description="购物车空空如也，快去挑点宝贝吧！"
          >
            <template #image>
              <img src="https://cdni.iconscout.com/illustration/premium/thumb/empty-cart-2130356-1800917.png" />
            </template>
            
            <div class="action-btn">
              <el-button
                type="primary"
                size="large"
                round
                class="go-shop-btn animate__animated animate__pulse animate__infinite"
                @click="$router.push('/')"
              >
                去逛逛
              </el-button>
            </div>
          </el-empty>
        </div>

        <div class="guess-like">
          <div class="section-title">
            <span class="line"></span>
            <span class="text"><el-icon><StarFilled /></el-icon> 猜你喜欢</span>
            <span class="line"></span>
          </div>
          
          <div class="like-grid">
            <div
              class="like-item"
              v-for="i in 4"
              :key="i"
              @click="$router.push('/product/101')"
            >
              <div class="img-box">
                <img src="https://img14.360buyimg.com/n0/jfs/t1/156906/18/41270/66426/6656e4c0F54c3046f/c28e85496660634c.jpg" />
              </div>
              <div class="name">Apple iPhone 15 Pro Max 钛金属 {{ i }}号机</div>
              <div class="price">¥8999.00</div>
            </div>
          </div>
        </div>
      </div>

      <div v-else>
        <div class="cart-thead">
          <div class="th th-chk">
            <el-checkbox v-model="checkAll" @change="handleCheckAllChange">全选</el-checkbox>
          </div>
          <div class="th th-item">商品信息</div>
          <div class="th th-price">单价</div>
          <div class="th th-amount">数量</div>
          <div class="th th-sum">小计</div>
          <div class="th th-op">操作</div>
        </div>

        <div class="cart-item-list">
          <div 
            v-for="item in cartList" 
            :key="item.id" 
            class="cart-item" 
            :class="{ 'is-checked': item.checked }"
          >
            <div class="td td-chk">
              <el-checkbox v-model="item.checked" @change="handleItemChange" />
            </div>
            <div class="td td-item">
              <div class="item-pic">
                <img :src="item.productPic" alt="" />
              </div>
              <div class="item-info">
                <div class="item-name" @click="$router.push(`/product/${item.productId}`)">{{ item.productName }}</div>
                <div class="item-sku">规格：{{ item.productAttr || '默认规格' }}</div>
              </div>
            </div>
            <div class="td td-price">¥{{ item.productPrice }}</div>
            <div class="td td-amount">
              <el-input-number v-model="item.quantity" :min="1" size="small" @change="handleQuantityChange(item)" />
            </div>
            <div class="td td-sum">
              <strong class="price">¥{{ (item.productPrice * item.quantity).toFixed(2) }}</strong>
            </div>
            <div class="td td-op">
              <el-button type="danger" link icon="Delete" @click="handleDelete(item.id)">删除</el-button>
            </div>
          </div>
        </div>
      </div>
    </div>

    <div class="cart-footer-bar" v-if="cartList.length > 0">
      <div class="select-all">
        <el-checkbox v-model="checkAll" @change="handleCheckAllChange">全选</el-checkbox>
        <span class="del-checked-btn" @click="handleDeleteBatch">删除选中的商品</span>
      </div>
      <div class="total-view">
        <span class="selected-count">已选商品 <em>{{ selectedCount }}</em> 件</span>
        <span class="total-price">
          合计：<em>¥{{ totalAmount.toFixed(2) }}</em>
        </span>
        <el-button 
          type="primary" 
          class="checkout-btn" 
          :disabled="selectedCount === 0" 
          @click="handleCheckout"
        >
          去结算
        </el-button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ShoppingCart, Edit, Wallet, Delete, StarFilled } from '@element-plus/icons-vue'
import { ElMessageBox, ElMessage } from 'element-plus'
import { getCartList, updateCartItemQuantity, deleteCartItem } from '@/api/cart'

const router = useRouter()

const cartList = ref([])
const checkAll = ref(false)

// 加载购物车列表
const loadCartList = async () => {
  try {
    const response = await getCartList()
    // 为每个商品添加checked属性
    cartList.value = (response || []).map(item => ({
      ...item,
      checked: false
    }))
  } catch (error) {
    ElMessage.error('获取购物车列表失败：' + (error.message || '网络错误'))
    console.error('获取购物车列表失败：', error)
    // 使用模拟数据作为备选
    cartList.value = [
      { id: 1, productId: 101, productName: 'X-Phone 15 Pro Max 钛金属', productPic: 'https://img14.360buyimg.com/n0/jfs/t1/156906/18/41270/66426/6656e4c0F54c3046f/c28e85496660634c.jpg', productAttr: '黑色 256G', productPrice: 8999.00, quantity: 1, checked: false },
      { id: 2, productId: 102, productName: 'Type-C 高速编织数据线', productPic: 'https://img10.360buyimg.com/n0/jfs/t1/186067/6/32779/53874/640989adF9f935395/36b8095c52402179.jpg', productAttr: '白色 1米', productPrice: 59.00, quantity: 2, checked: false },
    ]
  }
}

// 全选/取消全选
const handleCheckAllChange = (val) => {
  cartList.value.forEach(item => item.checked = val)
}

// 单个选择变化
const handleItemChange = () => {
  const checkedCount = cartList.value.filter(item => item.checked).length
  checkAll.value = checkedCount === cartList.value.length && cartList.value.length > 0
}

// 计算属性：总价
const totalAmount = computed(() => {
  let total = 0
  cartList.value.forEach(item => {
    if (item.checked) total += item.productPrice * item.quantity
  })
  return total
})

// 计算属性：选中数量
const selectedCount = computed(() => {
  return cartList.value.filter(item => item.checked).length
})

// 处理数量变更
const handleQuantityChange = async (row) => {
  try {
    await updateCartItemQuantity(row.id, row.quantity)
    ElMessage.success('更新商品数量成功')
  } catch (error) {
    ElMessage.error('更新商品数量失败：' + (error.message || '网络错误'))
    // 恢复原数量
    loadCartList()
  }
}

// 处理删除商品
const handleDelete = async (id) => {
  try {
    await deleteCartItem(id)
    ElMessage.success('删除商品成功')
    loadCartList()
  } catch (error) {
    ElMessage.error('删除商品失败：' + (error.message || '网络错误'))
  }
}

// 批量删除商品
const handleDeleteBatch = () => {
  const checkedItems = cartList.value.filter(item => item.checked)
  if (checkedItems.length === 0) {
    ElMessage.warning('请选择要删除的商品')
    return
  }
  
  ElMessageBox.confirm('确定要删除选中的商品吗?', '提示', {
    type: 'warning'
  }).then(async () => {
    try {
      // 批量删除逻辑，根据后端API调整
      for (const item of checkedItems) {
        await deleteCartItem(item.id)
      }
      ElMessage.success('删除成功')
      loadCartList()
    } catch (error) {
      ElMessage.error('删除失败：' + (error.message || '网络错误'))
    }
  }).catch(() => {
    // 用户取消删除
  })
}

// 处理去结算
const handleCheckout = () => {
  const checkedItems = cartList.value.filter(item => item.checked)
  if (checkedItems.length === 0) {
    ElMessage.warning('请选择要结算的商品')
    return
  }
  
  // 将选中的商品存储到sessionStorage，供结算页面使用
  sessionStorage.setItem('checkoutItems', JSON.stringify(checkedItems))
  
  // 跳转到结算页面
  router.push('/checkout')
}

// 页面挂载时加载购物车列表
onMounted(() => {
  loadCartList()
})
</script>

<style scoped>
.cart-container {
  width: 1200px;
  margin: 20px auto;
  min-height: 600px;
  padding-bottom: 80px; /* 防止被底部栏遮挡 */
}

/* 步骤条区域 */
.cart-header {
  background: #fff;
  padding: 40px 0;
  border-radius: 8px;
  margin-bottom: 20px;
  box-shadow: 0 2px 12px rgba(0,0,0,0.03);
}

.cart-body {
  background: #fff;
  border-radius: 8px;
  padding: 20px;
  min-height: 400px;
}

/* 自定义表头 */
.cart-thead {
  display: flex;
  height: 40px;
  line-height: 40px;
  background: #f5f7fa;
  color: #909399;
  font-size: 13px;
  border-radius: 4px;
  margin-bottom: 15px;

  .th { padding-left: 15px; }
  .th-chk { width: 80px; }
  .th-item { flex: 1; }
  .th-price { width: 120px; text-align: center; }
  .th-amount { width: 150px; text-align: center; }
  .th-sum { width: 120px; text-align: center; }
  .th-op { width: 100px; text-align: center; }
}

/* 商品行样式 */
.cart-item {
  display: flex;
  align-items: center;
  padding: 20px 0;
  border-bottom: 1px solid #eee;
  transition: background 0.3s;

  &:last-child { border-bottom: none; }
  
  /* 选中时行背景变色，增加交互感 */
  &.is-checked { background-color: #fffafa; }

  .td { padding-left: 15px; }
  .td-chk { width: 80px; }
  
  .td-item {
    flex: 1;
    display: flex;
    gap: 15px;
    
    .item-pic {
      width: 80px;
      height: 80px;
      border: 1px solid #eee;
      border-radius: 4px;
      overflow: hidden;
      img { width: 100%; height: 100%; object-fit: cover; }
    }
    .item-info {
      .item-name {
        font-size: 14px;
        color: #333;
        margin-bottom: 5px;
        cursor: pointer;
        &:hover { color: #409eff; }
      }
      .item-sku {
        font-size: 12px;
        color: #999;
      }
    }
  }

  .td-price { width: 120px; text-align: center; color: #666; }
  .td-amount { width: 150px; text-align: center; }
  .td-sum {
    width: 120px;
    text-align: center;
    .price { color: #e4393c; font-weight: bold; }
  }
  .td-op { width: 100px; text-align: center; }
}

/* --- 核心：吸底结算栏 --- */
.cart-footer-bar {
  position: fixed;
  bottom: 0;
  width: 1200px; /* 需与容器同宽 */
  background: #fff;
  z-index: 999;
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 20px;
  box-shadow: 0 -2px 10px rgba(0,0,0,0.05);
  border-radius: 0 0 8px 8px; /* 如果页面不是全屏背景，这里可以调整 */
  margin-bottom: 20px; /* 稍微悬浮一点 */
  
  .select-all {
    display: flex;
    align-items: center;
    gap: 20px;
    
    .del-checked-btn {
      font-size: 13px;
      color: #666;
      cursor: pointer;
      &:hover { color: #e4393c; }
    }
  }

  .total-view {
    display: flex;
    align-items: center;
    gap: 20px;

    .selected-count {
      font-size: 13px;
      color: #666;
      em { color: #e4393c; font-style: normal; font-weight: bold; margin: 0 2px; }
    }

    .total-price {
      font-size: 14px;
      em { color: #e4393c; font-size: 24px; font-weight: bold; font-style: normal; }
    }

    .checkout-btn {
      height: 40px;
      width: 120px;
      font-size: 16px;
      border-radius: 20px;
      background: linear-gradient(90deg, #ff9000, #ff5000);
      border: none;
      
      &:disabled {
        background: #ccc;
      }
    }
  }
}

/* --- 空状态区域美化 --- */
.empty-state {
  background: #fff;
  border-radius: 12px;
  padding: 40px 20px;
  text-align: center;
  
  .empty-content {
    margin-bottom: 60px;
    
    /* 调整 Element 自带的描述文字样式 */
    :deep(.el-empty__description p) {
      font-size: 16px;
      color: #999;
      margin-top: 10px;
    }
    
    .go-shop-btn {
      padding: 12px 40px;
      font-size: 16px;
      margin-top: 10px;
      box-shadow: 0 4px 15px rgba(64, 158, 255, 0.3); /* 按钮投影 */
    }
  }
}

/* --- 猜你喜欢模块 --- */
.guess-like {
  padding: 0 40px;
  
  .section-title {
    display: flex;
    align-items: center;
    justify-content: center;
    gap: 15px;
    margin-bottom: 30px;
    color: #333;
    font-size: 18px;
    font-weight: bold;
    
    .line {
      width: 50px;
      height: 1px;
      background: #ddd;
    }
    
    .el-icon { color: #e4393c; margin-right: 5px; }
  }
  
  .like-grid {
    display: grid;
    grid-template-columns: repeat(4, 1fr); /* 4列布局 */
    gap: 20px;
    
    .like-item {
      background: #fff;
      border: 1px solid #f0f0f0;
      border-radius: 8px;
      overflow: hidden;
      cursor: pointer;
      transition: all 0.3s;
      
      &:hover {
        transform: translateY(-5px);
        box-shadow: 0 8px 20px rgba(0,0,0,0.05);
      }
      
      .img-box {
        width: 100%;
        height: 200px;
        background: #f9f9f9;
        display: flex;
        align-items: center;
        justify-content: center;
        
        img { max-width: 80%; max-height: 80%; }
      }
      
      .name {
        font-size: 14px;
        color: #333;
        padding: 10px 15px 5px;
        white-space: nowrap;
        overflow: hidden;
        text-overflow: ellipsis;
      }
      
      .price {
        color: #e4393c;
        font-size: 16px;
        font-weight: bold;
        padding: 0 15px 15px;
      }
    }
  }
}
</style>