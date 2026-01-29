<template>
  <div class="address-container">
    <div class="header-actions">
      <h2>收货地址管理</h2>
      <el-button type="primary" icon="Plus" @click="handleAdd">新增收货地址</el-button>
    </div>

    <el-row :gutter="20">
      <el-col :span="8" v-for="(item, index) in addressList" :key="item.id">
        <div class="addr-card" :class="{ 'is-default': item.defaultStatus == 1 }">
          <div class="card-top">
            <span class="name">{{ item.name }}</span>
            <el-tag v-if="item.defaultStatus == 1" type="danger" size="small" effect="dark">默认</el-tag>
            <span v-else class="tag-placeholder"></span>
            <div class="actions">
              <el-button link type="primary" @click="handleEdit(item)">编辑</el-button>
              <el-popconfirm title="确定删除该地址吗？" @confirm="handleDeleteAddress(index)">
                <template #reference>
                  <el-button link type="danger">删除</el-button>
                </template>
              </el-popconfirm>
            </div>
          </div>
          <div class="card-content">
            <div class="row"><el-icon><Iphone /></el-icon> {{ item.phone }}</div>
            <div class="row"><el-icon><Location /></el-icon> {{ item.province }} {{ item.city }} {{ item.region }}</div>
            <div class="row detail">{{ item.detailAddress }}</div>
          </div>
          <div class="card-bottom" v-if="item.defaultStatus != 1">
            <el-button link type="info" size="small" @click="setAsDefault(index)">设为默认</el-button>
          </div>
        </div>
      </el-col>
    </el-row>

    <!-- 引入地址编辑组件 -->
    <AddressEdit ref="editRef" @success="loadAddressList" />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Iphone, Location } from '@element-plus/icons-vue'
// 导入新创建的地址编辑组件
import AddressEdit from '@/components/AddressEdit.vue'
import { getAddressList, deleteAddress, setDefaultAddress } from '@/api/address'

// 地址列表
const addressList = ref([])

// 页面挂载时获取地址列表
onMounted(() => {
  loadAddressList()
})

// 地址编辑组件引用
const editRef = ref(null)

// 新增地址
const handleAdd = () => {
  editRef.value.open()
}

// 编辑地址
const handleEdit = (row) => {
  editRef.value.open(row)
}

// 刷新地址列表
const loadAddressList = async () => {
  try {
    const data = await getAddressList()
    addressList.value = data
  } catch (error) {
    ElMessage.error('获取地址列表失败：' + (error.message || '网络错误'))
    // 使用模拟数据
    addressList.value = [
      { id: 1, name: '张三', phone: '13812345678', province: '北京市', city: '市辖区', region: '朝阳区', detailAddress: '三里屯 SOHO A座 1001', defaultStatus: 1 },
      { id: 2, name: '李四', phone: '13987654321', province: '上海市', city: '市辖区', region: '浦东新区', detailAddress: '陆家嘴金融中心', defaultStatus: 0 }
    ]
  }
}

// 删除地址
const handleDeleteAddress = async (index) => {
  const address = addressList.value[index]
  try {
    await deleteAddress(address.id)
    addressList.value.splice(index, 1)
    ElMessage.success('删除成功')
  } catch (error) {
    ElMessage.error('删除失败：' + (error.message || '网络错误'))
  }
}

// 设置默认地址
const setAsDefault = async (index) => {
  const address = addressList.value[index]
  try {
    await setDefaultAddress(address.id)
    // 更新本地数据
    addressList.value.forEach(item => item.defaultStatus = 0)
    addressList.value[index].defaultStatus = 1
    ElMessage.success('已设为默认地址')
  } catch (error) {
    ElMessage.error('设置默认地址失败：' + (error.message || '网络错误'))
  }
}
</script>

<style scoped>
.address-container {
  padding: 20px 0;
  text-align: left;
}
.header-actions { display: flex; justify-content: space-between; align-items: center; margin-bottom: 30px; }
.header-actions h2 { margin: 0; font-size: 20px; color: #303133; }
.addr-card {
  background: #fff; border: 1px solid #ebeef5; border-radius: 4px; padding: 20px;
  margin-bottom: 20px; position: relative; transition: all 0.3s;
}
.addr-card:hover { box-shadow: 0 4px 12px rgba(0,0,0,0.08); border-color: #dcdfe6; }
.addr-card.is-default { border-color: #ffba00; background-color: #fffcf5; }

.card-top { display: flex; justify-content: space-between; align-items: center; margin-bottom: 15px; }
.name { font-weight: bold; font-size: 16px; margin-right: 10px; }
.tag-placeholder { width: 44px; display: inline-block; }
.actions { display: flex; gap: 10px; }
.card-content { color: #606266; font-size: 14px; line-height: 1.8; min-height: 80px; }
.card-content .row { display: flex; align-items: center; gap: 8px; margin-bottom: 5px; }
.card-content .row.detail { margin-top: 10px; margin-bottom: 0; }
.card-bottom { margin-top: 10px; text-align: right; border-top: 1px solid #eee; padding-top: 10px;}
</style>