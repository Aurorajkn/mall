<template>
  <div class="checkout-container">
    <div class="page-title">填写并核对订单信息</div>
    
    <div class="checkout-content">
      <div class="section-box">
        <h3 class="section-title">收货人信息</h3>
        <div class="address-grid">
          <div
            class="addr-card"
            :class="{ active: selectedAddrId === item.id }"
            v-for="item in addressList"
            :key="item.id"
            @click="selectedAddrId = item.id"
          >
            <div class="card-top">
              <span class="name">{{ item.name }}</span>
              <el-tag size="small" v-if="item.isDefault">默认</el-tag>
            </div>
            <div class="card-body">
              <p>{{ item.phone }}</p>
              <p>{{ item.province }} {{ item.city }} {{ item.detail }}</p>
            </div>
            <div class="check-icon" v-if="selectedAddrId === item.id">
              <el-icon><Check /></el-icon>
            </div>
          </div>
          <div class="addr-card add-btn">
            <el-icon><Plus /></el-icon>
            <span>添加新地址</span>
          </div>
        </div>
      </div>

      <div class="section-box">
        <h3 class="section-title">送货清单</h3>
        <div class="order-items">
           <el-table :data="orderItems" stripe>
             <el-table-column label="商品" width="400">
                <template #default="{ row }">
                   <div class="goods-info">
                     <img :src="row.pic" class="thumb"/>
                     <span>{{ row.name }}</span>
                   </div>
                </template>
             </el-table-column>
             <el-table-column label="单价" prop="price">
                <template #default="{ row }">¥{{ row.price }}</template>
             </el-table-column>
             <el-table-column label="数量" prop="count" align="center" />
             <el-table-column label="小计" align="right">
                <template #default="{ row }">
                  <span class="sub-total">¥{{ row.price * row.count }}</span>
                </template>
             </el-table-column>
           </el-table>
        </div>
      </div>

      <div class="checkout-footer">
        <div class="price-detail">
          <div class="row"><span>商品件数：</span> {{ totalCount }} 件</div>
          <div class="row"><span>商品总价：</span> ¥{{ totalPrice }}</div>
          <div class="row"><span>运费：</span> ¥0.00</div>
        </div>
        <div class="final-bar">
          <div class="final-price">
            应付总额：<em>¥{{ totalPrice }}</em>
          </div>
          <div class="final-addr" v-if="currentAddress">
            寄送至：{{ currentAddress.province }} {{ currentAddress.detail }} 收货人：{{ currentAddress.name }}
          </div>
          <el-button type="danger" size="large" class="submit-btn" @click="submitOrder">提交订单</el-button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { Check, Plus } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { useRouter } from 'vue-router'

const router = useRouter()

// 模拟地址数据
const addressList = ref([
  { id: 1, name: '张三', phone: '138****0000', province: '北京市', city: '朝阳区', detail: '科技园路88号', isDefault: true },
  { id: 2, name: '李四', phone: '159****9999', province: '上海市', city: '浦东新区', detail: '陆家嘴环路100号', isDefault: false },
])
const selectedAddrId = ref(1)

// 模拟订单商品 (从购物车传过来的)
const orderItems = ref([
   { id: 101, name: 'X-Phone 15 Pro Max', price: 8999, count: 1, pic: 'https://img14.360buyimg.com/n0/jfs/t1/156906/18/41270/66426/6656e4c0F54c3046f/c28e85496660634c.jpg' }
])

const currentAddress = computed(() => addressList.value.find(i => i.id === selectedAddrId.value))
const totalCount = computed(() => orderItems.value.reduce((sum, item) => sum + item.count, 0))
const totalPrice = computed(() => orderItems.value.reduce((sum, item) => sum + item.price * item.count, 0))

const submitOrder = () => {
  // TODO: 调用后端创建订单 API
  ElMessage.success('订单提交成功，正在跳转支付...')
  // 模拟跳转
  setTimeout(() => {
    router.push('/user/orders') // 或者跳转到支付页
  }, 1000)
}
</script>

<style lang="scss" scoped>
.checkout-container {
  width: 1200px;
  margin: 20px auto;
  padding-bottom: 50px;
}
.page-title {
  font-size: 20px;
  margin-bottom: 20px;
  font-weight: normal;
}
.checkout-content {
  background: #fff;
  padding: 0 20px 20px;
  border-radius: 4px;
  border: 1px solid #eee;
}

.section-box {
  padding: 20px 0;
  border-bottom: 1px solid #eee;
  
  .section-title {
    font-size: 16px;
    margin-bottom: 20px;
    font-weight: bold;
    color: #333;
  }
}

/* 地址卡片 */
.address-grid {
  display: flex;
  flex-wrap: wrap;
  gap: 15px;
  
  .addr-card {
    width: 240px;
    height: 120px;
    border: 1px solid #ddd;
    padding: 15px;
    cursor: pointer;
    position: relative;
    border-radius: 4px;
    transition: all 0.2s;
    
    &:hover { border-color: #409eff; }
    
    &.active {
      border-color: #e4393c; /* 选中红框 */
      background: #fffbfb;
      
      .check-icon {
        position: absolute;
        bottom: 0;
        right: 0;
        width: 0;
        height: 0;
        border-style: solid;
        border-width: 0 0 20px 20px;
        border-color: transparent transparent #e4393c transparent;
        
        .el-icon {
          position: absolute;
          right: 0px;
          bottom: -20px;
          color: #fff;
          font-size: 12px;
        }
      }
    }
    
    .card-top {
      display: flex;
      justify-content: space-between;
      margin-bottom: 10px;
      font-weight: bold;
      color: #333;
    }
    .card-body {
      color: #666;
      font-size: 12px;
      line-height: 1.5;
    }
  }

  .add-btn {
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    color: #999;
    .el-icon { font-size: 24px; margin-bottom: 5px; }
  }
}

.goods-info {
  display: flex;
  align-items: center;
  gap: 10px;
  .thumb { width: 50px; height: 50px; object-fit: cover; border: 1px solid #eee; }
}
.sub-total { color: #e4393c; font-weight: bold; }

/* 底部结算栏 */
.checkout-footer {
  margin-top: 30px;
  text-align: right;
  
  .price-detail {
    margin-bottom: 20px;
    font-size: 14px;
    color: #666;
    .row { margin-bottom: 10px; }
  }
  
  .final-bar {
    background: #f4f4f4;
    padding: 20px;
    border-radius: 4px;
    
    .final-price {
      font-size: 14px;
      color: #999;
      margin-bottom: 10px;
      em { font-size: 28px; color: #e4393c; font-weight: bold; font-style: normal; }
    }
    
    .final-addr {
      color: #999;
      font-size: 13px;
      margin-bottom: 15px;
    }
    
    .submit-btn {
      width: 160px;
      font-size: 18px;
    }
  }
}
</style>