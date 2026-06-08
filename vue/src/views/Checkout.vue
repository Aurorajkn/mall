<template>
  <div class="checkout-container">
    <div class="step-bar">
      <el-steps :active="1" finish-status="success" simple>
        <el-step title="查看购物车" />
        <el-step title="确认订单信息" />
        <el-step title="支付订单" />
      </el-steps>
    </div>

    <el-card shadow="never" class="section">
      <div slot="header" class="section-header">收货地址</div>
      <el-radio-group v-model="selectedAddress" class="address-grid">
        <el-radio 
          v-for="addr in addresses" 
          :key="addr.id" 
          border 
          :label="addr.id" 
          class="address-item"
        >
          <div class="addr-name">
            {{ addr.name }} 
            <el-tag v-if="addr.defaultStatus === 1" size="small" type="danger">默认</el-tag>
          </div>
          <div class="addr-detail">{{ addr.province }} {{ addr.city }} {{ addr.region }} {{ addr.detailAddress }}</div>
          <div class="addr-phone">{{ addr.phone }}</div>
        </el-radio>
      </el-radio-group>
      <div class="add-new">
        <el-button type="primary" link icon="Plus" @click="handleAddNewAddress">使用新地址</el-button>
      </div>
    </el-card>

    <!-- 地址编辑弹窗 -->
    <AddressEdit ref="addressEditRef" @success="handleAddressSuccess" />

    <el-card shadow="never" class="section">
      <div class="section-header">商品清单</div>
      <el-table :data="orderItems" stripe>
        <el-table-column width="80">
          <template #default="{ row }">
            <el-image :src="row.productPic" style="width: 50px; height: 50px; border-radius: 4px;" :fit="'cover'" />
          </template>
        </el-table-column>
        <el-table-column label="商品名称" width="300">
          <template #default="{ row }">
            {{ row.productName }}
          </template>
        </el-table-column>
        <el-table-column label="规格" width="120">
          <template #default="{ row }">
            {{ row.productSpec || '无规格' }}
          </template>
        </el-table-column>
        <el-table-column label="单价" width="120">
          <template #default="{ row }">¥{{ row.productPrice }}</template>
        </el-table-column>
        <el-table-column label="数量" width="100">
          <template #default="{ row }">
            {{ row.quantity }}
          </template>
        </el-table-column>
        <el-table-column label="小计" width="120" align="right">
          <template #default="{ row }">
            <span style="color: #f56c6c; font-weight: bold;">¥{{ (row.productPrice * row.quantity).toFixed(2) }}</span>
          </template>
        </el-table-column>
      </el-table>
      
      <div class="order-remark">
        <el-input v-model="remark" placeholder="选填：买家留言（50字以内）" maxlength="50" show-word-limit />
      </div>
    </el-card>

    <div class="checkout-footer">
      <div class="price-box">
        <span>应付总额：</span>
        <span class="total-price">¥ {{ totalPrice.toFixed(2) }}</span>
      </div>
      <el-button type="danger" size="large" class="submit-btn" :loading="loading" @click="submitOrder">提交订单</el-button>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { useRouter } from 'vue-router'
import { getAddressList } from '@/api/address'
import { submitOrder as submitOrderApi } from '@/api/order'
// 导入地址编辑组件
import AddressEdit from '@/components/AddressEdit.vue'

const router = useRouter()
const selectedAddress = ref('')
const remark = ref('')
const addresses = ref([])
const orderItems = ref([])
const loading = ref(false)
// 地址编辑组件引用
const addressEditRef = ref(null)

// 计算总价
const totalPrice = ref(0)

// 从 sessionStorage 获取购物车选中的商品
const loadCartItems = () => {
  const items = sessionStorage.getItem('checkoutItems')
  if (items) {
    orderItems.value = JSON.parse(items)
    // 计算总价
    calculateTotalPrice()
  } else {
    ElMessage.warning('请先选择商品')
    router.push('/cart')
  }
}

// 计算总价
const calculateTotalPrice = () => {
  totalPrice.value = orderItems.value.reduce((sum, item) => {
    return sum + (item.productPrice * item.quantity)
  }, 0)
}

// 加载地址列表
const loadAddresses = async () => {
  try {
    const response = await getAddressList()
    addresses.value = response || []
    if (addresses.value.length > 0) {
      // 设置默认地址为选中状态
      const defaultAddr = addresses.value.find(addr => addr.defaultStatus === 1)
      selectedAddress.value = (defaultAddr || addresses.value[0]).id
    }
  } catch (error) {
    ElMessage.error('获取地址列表失败：' + (error.message || '网络错误'))
    console.error('获取地址列表失败：', error)
  }
}

// 提交订单
const submitOrder = async () => {
  loading.value = true
  try {
    // 1. 获取选中的地址信息
    const selectedAddr = addresses.value.find(addr => addr.id === selectedAddress.value)
    if (!selectedAddr) {
      ElMessage.warning('请选择收货地址')
      return
    }
    
    // 2. 构造订单请求数据
    const orderInfo = {
      cartItems: orderItems.value,
      totalAmount: totalPrice.value,
      payAmount: totalPrice.value, // 暂时不考虑优惠，支付金额等于总金额
      address: selectedAddr,
      note: remark.value
    }
    
    // 3. 调用后端API提交订单
    const result = await submitOrderApi(orderInfo)
    
    // 4. 处理成功结果
    ElMessage.success('订单创建成功！正在跳转支付...')
    // 清空sessionStorage中的购物车数据
    sessionStorage.removeItem('checkoutItems')
    // 跳转到支付页面，使用replace防止用户通过后退按钮回到支付页面
      setTimeout(() => {
        // 从返回结果中获取订单信息
        const orderId = result?.id || '1'
        const orderSn = result?.orderSn || '2024011612345678'
        const totalAmount = result?.totalAmount || totalPrice.value
        const createTime = result?.createTime || new Date().toISOString()
        router.replace(`/pay?orderId=${orderId}&orderSn=${orderSn}&totalAmount=${totalAmount}&createTime=${createTime}`)
      }, 1500)
  } catch (error) {
    ElMessage.error('提交订单失败：' + (error.message || '网络错误'))
    console.error('提交订单失败：', error)
  } finally {
    loading.value = false
  }
}

// 处理使用新地址
const handleAddNewAddress = () => {
  // 调用地址编辑组件的open方法
  addressEditRef.value.open()
}

// 地址保存成功回调
const handleAddressSuccess = () => {
  // 重新加载地址列表
  loadAddresses()
}

// 页面挂载时加载数据
onMounted(() => {
  loadCartItems()
  loadAddresses()
})
</script>

<style scoped>
.checkout-container { width: 100%; max-width: 100%; margin: 20px 0; padding: 0 20px; box-sizing: border-box; }
.step-bar { margin-bottom: 30px; text-align: left; }
.section { margin-bottom: 20px; text-align: left; }
.section-header { font-size: 16px; font-weight: bold; margin-bottom: 15px; text-align: left; }
.address-grid { display: flex; gap: 20px; flex-wrap: wrap; }
.address-item { width: 260px; height: 120px; padding: 15px; display: flex; flex-direction: column; justify-content: space-around; align-items: flex-start; margin-right: 0 !important; text-align: left; }
.addr-name { font-weight: bold; font-size: 16px; margin-bottom: 5px; }
.addr-detail { color: #666; font-size: 13px; line-height: 1.4; white-space: normal; }
.add-new { margin-top: 15px; text-align: left; }
.order-remark { margin-top: 20px; width: 50%; margin-left: auto; text-align: right; }
.checkout-footer { position: fixed; bottom: 0; left: 0; width: 100%; background: #fff; border-top: 1px solid #ebeef5; padding: 15px 0; z-index: 100; box-shadow: 0 -2px 10px rgba(0,0,0,0.05); text-align: center; }
.price-box { max-width: 1000px; margin: 0 auto; display: flex; justify-content: flex-end; align-items: center; padding-right: 20px; box-sizing: border-box; }
.total-price { color: #f56c6c; font-size: 28px; font-weight: bold; margin-left: 10px; margin-right: 20px; }
.submit-btn { margin-right: 20px; }
</style>