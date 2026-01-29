<template>
  <div class="profile-container">
    <h2 class="page-title">个人信息</h2>
    
    <el-tabs type="border-card" class="profile-tabs">
      
      <el-tab-pane label="基本资料">
        <div class="basic-info-wrapper">
          <div class="avatar-section">
            <el-avatar :size="100" :src="userInfo.avatar" />
            <el-upload
              class="avatar-uploader"
              action="#"
              :show-file-list="false"
              :before-upload="beforeAvatarUpload">
              <el-button type="primary" link style="margin-top: 10px;">更换头像</el-button>
            </el-upload>
            <div class="tips">支持 JPG, PNG 格式，大小不超过 2MB</div>
          </div>

          <el-form :model="userInfo" label-width="80px" class="info-form">
            <el-form-item label="用户名">
              <el-input v-model="userInfo.username" disabled />
              <span class="form-tip">用户名不可修改</span>
            </el-form-item>
            <el-form-item label="昵称">
              <el-input v-model="userInfo.nickname" />
            </el-form-item>
            <el-form-item label="手机号">
              <el-input v-model="userInfo.phone" />
            </el-form-item>
            <el-form-item label="邮箱">
              <el-input v-model="userInfo.email" />
            </el-form-item>
            <el-form-item label="性别">
              <el-radio-group v-model="userInfo.gender">
                <el-radio label="1">男</el-radio>
                <el-radio label="2">女</el-radio>
                <el-radio label="3">保密</el-radio>
              </el-radio-group>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="saveInfo">保存修改</el-button>
            </el-form-item>
          </el-form>
        </div>
      </el-tab-pane>

      <el-tab-pane label="账号安全">
        <el-form :model="pwdForm" :rules="pwdRules" ref="pwdRef" label-width="100px" class="pwd-form">
          <el-form-item label="原密码" prop="oldPwd">
            <el-input v-model="pwdForm.oldPwd" type="password" show-password />
          </el-form-item>
          <el-form-item label="新密码" prop="newPwd">
            <el-input v-model="pwdForm.newPwd" type="password" show-password />
          </el-form-item>
          <el-form-item label="确认密码" prop="confirmPwd">
            <el-input v-model="pwdForm.confirmPwd" type="password" show-password />
          </el-form-item>
          <el-form-item>
            <el-button type="success" @click="updatePassword">确认修改</el-button>
          </el-form-item>
        </el-form>
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script setup>
import { reactive, ref, onMounted, computed } from 'vue'
import { ElMessage, ElLoading } from 'element-plus'
import { useUserStore } from '@/store/user'
import { getUserInfo, updateUserInfo, updatePassword as updateUserPassword, uploadAvatar } from '@/api/user'
import { useRouter } from 'vue-router'

const userStore = useUserStore()
const router = useRouter()
const loading = ref(false)
const pwdRef = ref(null)

// --- 基本资料逻辑 ---
const userInfo = reactive({
  username: '',
  nickname: '',
  phone: '',
  email: '',
  gender: '0',
  avatar: 'https://picsum.photos/id/237/200/200'
})

// 页面加载时获取用户信息
onMounted(() => {
  fetchUserInfo()
})

// 获取用户信息
const fetchUserInfo = async () => {
  try {
    const data = await getUserInfo()
    // 将性别值转换为字符串类型，确保与radio的label类型匹配
    if (data.gender !== undefined && data.gender !== null) {
      data.gender = String(data.gender)
    } else {
      data.gender = '3' // 默认值为保密
    }
    Object.assign(userInfo, data)
    // 更新store中的用户信息
    userStore.updateUserInfo(data)
  } catch (error) {
    ElMessage.error('获取用户信息失败')
  }
}

const beforeAvatarUpload = async (rawFile) => {
  if (rawFile.type !== 'image/jpeg' && rawFile.type !== 'image/png') {
    ElMessage.error('头像必须是 JPG 或 PNG 格式!')
    return false
  } else if (rawFile.size / 1024 / 1024 > 2) {
    ElMessage.error('头像大小不能超过 2MB!')
    return false
  }
  
  try {
    // 调用上传头像API
    const avatarUrl = await uploadAvatar(rawFile)
    // 更新本地用户信息
    userInfo.avatar = avatarUrl
    // 更新store中的用户信息
    userStore.updateUserInfo(userInfo)
    ElMessage.success('头像上传成功')
  } catch (error) {
    ElMessage.error('头像上传失败：' + (error.response?.data?.message || error.message))
  }
  return false // 阻止自动上传，已手动处理上传逻辑
}

const saveInfo = async () => {
  try {
    loading.value = true
    await updateUserInfo(userInfo)
    userStore.updateUserInfo(userInfo)
    ElMessage.success('个人资料保存成功')
  } catch (error) {
    ElMessage.error('保存失败，请稍后重试')
  } finally {
    loading.value = false
  }
}

// --- 修改密码逻辑 ---
const pwdForm = reactive({
  oldPwd: '',
  newPwd: '',
  confirmPwd: ''
})

const validatePass2 = (rule, value, callback) => {
  if (value === '') {
    callback(new Error('请再次输入密码'))
  } else if (value !== pwdForm.newPwd) {
    callback(new Error('两次输入密码不一致!'))
  } else {
    callback()
  }
}

const pwdRules = {
  oldPwd: [{ required: true, message: '请输入原密码', trigger: 'blur' }],
  newPwd: [{ required: true, message: '请输入新密码', trigger: 'blur' }, { min: 6, message: '密码长度不能小于6位', trigger: 'blur' }],
  confirmPwd: [{ validator: validatePass2, trigger: 'blur' }]
}

const updatePassword = async () => {
  pwdRef.value.validate(async (valid) => {
    if (valid) {
      try {
        loading.value = true
        await updateUserPassword({
          oldPassword: pwdForm.oldPwd,
          newPassword: pwdForm.newPwd,
          confirmPassword: pwdForm.confirmPwd
        })
        ElMessage.success('密码修改成功，请重新登录')
        // 清除token，跳转登录页
        userStore.logout()
        router.push('/login')
      } catch (error) {
        ElMessage.error('密码修改失败：' + (error.response?.data?.message || error.message))
      } finally {
        loading.value = false
      }
    }
  })
}
</script>

<style scoped>
.page-title { font-size: 20px; margin-top: 0; margin-bottom: 20px; text-align: left; }
.profile-tabs { min-height: 400px; }

/* 基本资料布局 */
.basic-info-wrapper { display: flex; padding: 20px 0; }
.avatar-section { width: 200px; text-align: center; border-right: 1px solid #eee; margin-right: 40px; padding-top: 20px; }
.avatar-section .tips { font-size: 12px; color: #999; margin-top: 10px; }
.info-form { width: 400px; text-align: left; }
.form-tip { color: #999; font-size: 12px; margin-left: 10px; }

/* 密码表单布局 */
.pwd-form { width: 400px; margin-top: 30px; text-align: left; }
</style>