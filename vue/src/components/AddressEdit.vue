<template>
  <el-dialog
    :title="isEdit ? '编辑收货地址' : '新增收货地址'"
    v-model="visible"
    width="500px"
    @close="resetForm"
  >
    <el-form :model="form" :rules="rules" ref="formRef" label-width="80px">
      
      <el-form-item label="收货人" prop="name">
        <el-input v-model="form.name" placeholder="请输入姓名" />
      </el-form-item>
      <el-form-item label="手机号" prop="phone">
        <el-input v-model="form.phone" placeholder="请输入手机号" />
      </el-form-item>

      <el-form-item label="所在地区" prop="regionCode">
        <el-select
          v-model="form.province"
          placeholder="请选择省份"
          style="width: 100px; margin-right: 10px"
          @change="handleProvinceChange"
        >
          <el-option
            v-for="province in provinces"
            :key="province.province"
            :label="province.province"
            :value="province.province"
          />
        </el-select>
        <el-select
          v-model="form.city"
          placeholder="请选择城市"
          style="width: 100px; margin-right: 10px"
          @change="handleCityChange"
        >
          <el-option
            v-for="city in cities"
            :key="city.city"
            :label="city.city"
            :value="city.city"
          />
        </el-select>
        <el-select
          v-model="form.region"
          placeholder="请选择区县"
          style="width: 100px"
        >
          <el-option
            v-for="area in areas"
            :key="area.area"
            :label="area.area"
            :value="area.area"
          />
        </el-select>
      </el-form-item>

      <el-form-item label="详细地址" prop="detailAddress">
        <el-autocomplete
          v-model="form.detailAddress"
          :fetch-suggestions="querySearchAsync"
          placeholder="街道、楼牌号等"
          style="width: 100%"
          @select="handleAddressSelect"
        />
      </el-form-item>

      <el-form-item label="默认地址">
        <el-switch v-model="form.defaultStatus" :active-value="1" :inactive-value="0" />
      </el-form-item>
    </el-form>

    <template #footer>
      <span class="dialog-footer">
        <el-button @click="visible = false">取消</el-button>
        <el-button type="primary" @click="submitForm" :loading="loading">确定</el-button>
      </span>
    </template>
  </el-dialog>
</template>

<script setup>

import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getProvinces, getCities, getAreas } from '@/api/region'
import { saveAddress } from '@/api/address'

// --- Props & Emits ---
const props = defineProps(['modelValue']) // 用于 v-model 控制显示隐藏
const emit = defineEmits(['update:modelValue', 'success'])

// --- 状态定义 ---
const visible = ref(false)
const isEdit = ref(false)
const loading = ref(false)
const formRef = ref(null)
const cascaderRef = ref(null)

// 表单数据
const form = reactive({
  id: null,
  name: '',
  phone: '',
  province: '',
  city: '',
  region: '',
  detailAddress: '',
  defaultStatus: 0
})

// 省份列表
const provinces = ref([])
// 城市列表
const cities = ref([])
// 区县列表
const areas = ref([])
// 校验规则
const rules = {
  name: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
  phone: [{ required: true, message: '请输入手机号', trigger: 'blur' }],
  province: [{ required: true, message: '请选择省份', trigger: 'change' }],
  city: [{ required: true, message: '请选择城市', trigger: 'change' }],
  region: [{ required: true, message: '请选择区县', trigger: 'change' }],
  detailAddress: [{ required: true, message: '请输入详细地址', trigger: 'blur' }]
}

// 省份变化时，获取该省下的城市
const handleProvinceChange = async () => {
  if (form.province) {
    try {
      // 先从省份列表中查找省份ID
      const province = provinces.value.find(item => item.province === form.province)
      if (province) {
        // 获取该省下的城市
        const data = await getCities(province.provinceID)
        cities.value = data
        // 重置城市和区县
        form.city = ''
        areas.value = []
        form.region = ''
      }
    } catch (error) {
      console.error('获取城市列表失败:', error)
      ElMessage.error('获取城市列表失败')
    }
  }
}

// 城市变化时，获取该城市下的区县
const handleCityChange = async () => {
  if (form.city) {
    try {
      // 先从省份列表中查找省份ID
      const province = provinces.value.find(item => item.province === form.province)
      if (province) {
        // 获取该省下的城市
        const cityData = await getCities(province.provinceID)
        // 从城市列表中查找城市ID
        const city = cityData.find(item => item.city === form.city)
        if (city) {
          // 获取该城市下的区县
          const data = await getAreas(city.cityID)
          areas.value = data
          // 重置区县
          form.region = ''
        }
      }
    } catch (error) {
      console.error('获取区县列表失败:', error)
      ElMessage.error('获取区县列表失败')
    }
  }
}

// 页面挂载时加载所有省份数据
onMounted(async () => {
  try {
    const data = await getProvinces()
    provinces.value = data
  } catch (error) {
    console.error('获取省份列表失败:', error)
    ElMessage.error('获取省份列表失败')
  }
})

// --- 表单提交 ---
const submitForm = () => {
  formRef.value.validate(async (valid) => {
    if (valid) {
      loading.value = true
      try {
        // 调用后端 API 保存
        await saveAddress(form)
        ElMessage.success('保存成功')
        emit('success')
        visible.value = false
      } catch (error) {
        ElMessage.error('保存失败：' + (error.message || '网络错误'))
      } finally {
        loading.value = false
      }
    }
  })
}

// 打开弹窗供父组件调用
const open = (row) => {
  visible.value = true
  if (row) {
    isEdit.value = true
    // 赋值
    Object.assign(form, row)
    // 延迟一下，确保省份列表已经加载完成
    setTimeout(async () => {
      // 如果有省份，加载该省下的城市
      if (form.province) {
        try {
          // 先从省份列表中查找省份ID
          const province = provinces.value.find(item => item.province === form.province)
          if (province) {
            // 获取该省下的城市
            const cityData = await getCities(province.provinceID)
            cities.value = cityData
            // 如果有城市，加载该城市下的区县
            if (form.city) {
              // 从城市列表中查找城市ID
              const city = cityData.find(item => item.city === form.city)
              if (city) {
                // 获取该城市下的区县
                const areaData = await getAreas(city.cityID)
                areas.value = areaData
              }
            }
          }
        } catch (error) {
          console.error('获取城市或区县列表失败:', error)
          ElMessage.error('获取城市或区县列表失败')
        }
      }
    }, 100)
  } else {
    isEdit.value = false
    // 直接重置表单，不延迟
    resetForm()
  }
}

const resetForm = () => {
  form.id = null
  form.name = ''
  form.phone = ''
  form.province = ''
  form.city = ''
  form.region = ''
  form.detailAddress = ''
  form.defaultStatus = 0
  // 重置地区数据
  cities.value = []
  areas.value = []
  if(formRef.value) formRef.value.resetFields()
}

// 暴露 open 方法给父组件
defineExpose({ open })
</script>