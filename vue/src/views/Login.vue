<template>
  <div class="login-container">
    <div class="background-layer">
      <div class="shape shape-1"></div>
      <div class="shape shape-2"></div>
      <div class="shape shape-3"></div>
    </div>

    <div class="login-card animate__animated animate__fadeInUp">
      <div class="card-header">
        <div class="logo-area">MALL.</div>
        <h2 class="title">欢迎回来</h2>
        <p class="subtitle">登录您的 Mall. 商城账号</p>
      </div>

      <el-tabs v-model="activeTab" stretch class="login-tabs">
        <el-tab-pane label="登录" name="login">
          <el-form 
            ref="loginRef" 
            :model="loginForm" 
            :rules="loginRules" 
            class="login-form" 
            size="large"
          >
            <el-form-item prop="username">
              <el-input 
                v-model="loginForm.username" 
                placeholder="请输入用户名/手机号" 
                :prefix-icon="User"
              />
            </el-form-item>
            
            <el-form-item prop="password">
              <el-input 
                v-model="loginForm.password" 
                type="password" 
                placeholder="请输入密码" 
                :prefix-icon="Lock" 
                show-password
                @keyup.enter="handleLogin"
              />
            </el-form-item>

            <el-form-item prop="code">
              <div class="captcha-row">
                <el-input
                  v-model="loginForm.code"
                  placeholder="验证码"
                  prefix-icon="Key"
                  size="large"
                  style="flex: 1; margin-right: 10px;"
                  @keyup.enter="handleLogin"
                />
                <img :src="captchaImg" @click="getCaptcha" class="captcha-img" title="点击刷新" />
              </div>
            </el-form-item>

            <div class="form-options">
              <el-checkbox v-model="loginForm.remember">记住我</el-checkbox>
              <el-link type="primary" :underline="false">忘记密码？</el-link>
            </div>

            <el-button 
              type="primary" 
              class="submit-btn hover-effect" 
              :loading="loading" 
              @click="handleLogin"
            >
              立即登录
            </el-button>
          </el-form>
        </el-tab-pane>

        <el-tab-pane label="注册" name="register">
          <el-form 
            ref="regRef" 
            :model="regForm" 
            :rules="regRules" 
            class="login-form" 
            size="large"
          >
            <el-form-item prop="username">
              <el-input 
                v-model="regForm.username" 
                placeholder="设置用户名" 
                :prefix-icon="User"
              />
            </el-form-item>
            <el-form-item prop="password">
              <el-input 
                v-model="regForm.password" 
                type="password" 
                placeholder="设置密码" 
                :prefix-icon="Lock" 
                show-password
              />
            </el-form-item>
            <el-form-item prop="confirmPassword">
              <el-input 
                v-model="regForm.confirmPassword" 
                type="password" 
                placeholder="确认密码" 
                :prefix-icon="Lock" 
                show-password
              />
            </el-form-item>

            <el-button 
              type="primary" 
              class="submit-btn hover-effect" 
              :loading="loading" 
              @click="handleRegister"
            >
              注册账号
            </el-button>
          </el-form>
        </el-tab-pane>
      </el-tabs>

      <div class="card-footer">
        {{ activeTab === 'login' ? '还没有账号？' : '已有账号？' }}
        <span class="link" @click="activeTab = activeTab === 'login' ? 'register' : 'login'">
          {{ activeTab === 'login' ? '免费注册' : '立即登录' }}
        </span>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { User, Lock, Key } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import request from '@/utils/request' // 使用封装的 request.js
import { useUserStore } from '@/store/user'

const router = useRouter()
const userStore = useUserStore()
const activeTab = ref('login')
const loading = ref(false)
const loginRef = ref(null)
const regRef = ref(null)

// 定义表单数据，增加 code 和 uuid
const loginForm = reactive({
  username: '',
  password: '',
  code: '',
  uuid: '',
  remember: false
})
const regForm = reactive({ username: '', password: '', confirmPassword: '' })

const captchaImg = ref('') // 存储 Base64 图片

// 登录表单验证规则
const loginRules = {
  username: [
    { required: true, message: '请输入用户名/手机号', trigger: 'blur' },
    { min: 3, max: 20, message: '用户名长度在 3 到 20 个字符', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度在 6 到 20 个字符', trigger: 'blur' }
  ],
  code: [
    { required: true, message: '请输入验证码', trigger: 'blur' },
    { len: 4, message: '验证码长度为 4 个字符', trigger: 'blur' }
  ]
}

// 注册表单验证规则
const regRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '用户名长度在 3 到 20 个字符', trigger: 'blur' },
    {
      validator: (rule, value, callback) => {
        // 用户名只能包含字母、数字、下划线
        const reg = /^[a-zA-Z0-9_]+$/
        if (!reg.test(value)) {
          callback(new Error('用户名只能包含字母、数字、下划线'))
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度在 6 到 20 个字符', trigger: 'blur' },
    { validator: (rule, value, callback) => {
        // 密码至少包含字母和数字
        const reg = /^(?=.*[a-zA-Z])(?=.*\d).+$/;
        if (!reg.test(value)) {
          callback(new Error('密码至少包含字母和数字'))
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ],
  confirmPassword: [
    { required: true, message: '请再次输入密码', trigger: 'blur' },
    {
      validator: (rule, value, callback) => {
        if (value !== regForm.password) {
          callback(new Error('两次输入密码不一致'))
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ]
}

// 获取验证码的方法
const getCaptcha = async () => {
  try {
    // 使用封装的 request.js 请求验证码
    const data = await request.get('/auth/captcha')
    
    loginForm.uuid = data.uuid
    // Hutool 的 getImageBase64() 不带前缀，需要手动加
    captchaImg.value = 'data:image/png;base64,' + data.img
  } catch (error) {
    ElMessage.error('获取验证码失败：' + (error.response?.data?.message || error.message))
  }
}

// 页面加载时获取一次验证码
onMounted(() => {
  getCaptcha()
})

const handleLogin = () => {
  loginRef.value.validate(async (valid) => {
    if (valid) {
      loading.value = true
      try {
        // 发送登录请求
        const token = await request.post('/auth/login', {
          username: loginForm.username,
          password: loginForm.password,
          code: loginForm.code,
          uuid: loginForm.uuid
        })
        
        // 模拟获取用户信息（实际项目中应该调用 /api/user/info 接口）
        const userInfo = {
          username: loginForm.username,
          avatar: 'https://picsum.photos/id/237/200/200',
          role: 'user'
        }
        
        // 使用 Pinia 管理登录状态
        userStore.setLogin(token, userInfo)
        
        ElMessage.success('登录成功')
        
        // 登录成功后跳转到之前访问的页面或首页
        const redirect = router.currentRoute.value.query.redirect || '/'
        router.push(redirect)
      } catch (e) {
        ElMessage.error('登录失败：' + (e.response?.data?.message || e.message || '用户名或密码错误'))
        getCaptcha()
      } finally {
        loading.value = false
      }
    }
  })
}

const handleRegister = () => {
  regRef.value.validate(async (valid) => {
    if (valid) {
      loading.value = true
      try {
        // 发送注册请求
        await request.post('/auth/register', regForm)
        ElMessage.success('注册成功，请登录')
        // 注册成功后跳转到登录页面
        activeTab.value = 'login'
        // 清空注册表单
        regForm.username = ''
        regForm.password = ''
        regForm.confirmPassword = ''
      } catch (e) {
        ElMessage.error('注册失败：' + (e.response?.data?.message || e.message || '注册异常'))
      } finally {
        loading.value = false
      }
    }
  })
}
</script>

<style scoped>
.login-container {
  position: relative;
  width: 100vw;
  height: 100vh;
  display: flex;
  justify-content: center;
  align-items: center;
  overflow: hidden;
  background-color: #f0f2f5; /* 浅灰底色 */
}

/* --- ✨ 极光流动加强版 --- */
.background-layer {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  z-index: 0;
  overflow: hidden;

  .shape {
    position: absolute;
    filter: blur(100px); /* 加大模糊力度，让边缘更融合 */
    opacity: 0.6;
    will-change: transform; /* 告诉浏览器我们要动了，开启硬件加速 */
    border-radius: 50%;
  }

  /* 第一个光球：深蓝/紫 - 左上角 */
  .shape-1 {
    width: 700px;
    height: 700px;
    background: #409eff;
    top: -150px;
    left: -150px;
    /* 组合动画：位置移动 + 形状呼吸 */
    animation: flowOne 10s infinite alternate cubic-bezier(0.4, 0, 0.2, 1);
  }

  /* 第二个光球：紫红/粉 - 右下角 */
  .shape-2 {
    width: 600px;
    height: 600px;
    background: #9c27b0;
    bottom: -150px;
    right: -100px;
    animation: flowTwo 12s infinite alternate cubic-bezier(0.4, 0, 0.2, 1);
  }

  /* 第三个光球：青色/亮蓝 - 中间游走 */
  .shape-3 {
    width: 500px;
    height: 500px;
    background: #00bcd4;
    top: 50%;
    left: 50%;
    transform: translate(-50%, -50%); /* 初始居中 */
    opacity: 0.5;
    animation: flowThree 8s infinite alternate ease-in-out;
  }
}

/* --- 关键帧动画：大幅度位移 + 旋转 --- */

@keyframes flowOne {
  0% {
    transform: translate(0, 0) rotate(0deg) scale(1);
    border-radius: 50%;
  }
  100% {
    /* 移动 400px，旋转 45度，变成椭圆 */
    transform: translate(400px, 300px) rotate(45deg) scale(1.1);
    border-radius: 40% 60% 70% 30% / 40% 50% 60% 50%;
  }
}

@keyframes flowTwo {
  0% {
    transform: translate(0, 0) rotate(0deg) scale(1);
  }
  100% {
    /* 向反方向大幅移动 */
    transform: translate(-300px, -200px) rotate(-30deg) scale(1.2);
  }
}

@keyframes flowThree {
  0% {
    transform: translate(-50%, -50%) scale(0.8);
  }
  50% {
    transform: translate(-20%, -20%) scale(1.1); /* 游走到右下 */
  }
  100% {
    transform: translate(-80%, -80%) scale(0.9); /* 游走到左上 */
  }
}

/* --- 登录卡片保持不变 --- */
.login-card {
  position: relative;
  z-index: 10; /* 确保在光之上 */
  width: 420px;
  padding: 50px 40px;
  border-radius: 16px;
  
  /* 增加透明度，让背景光透出来更多 */
  background: rgba(255, 255, 255, 0.6);
  backdrop-filter: blur(25px); /* 毛玻璃模糊度 */
  -webkit-backdrop-filter: blur(25px);
  
  border: 1px solid rgba(255, 255, 255, 0.6);
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.05);

  /* 下面的样式照旧... */
  .card-header {
    text-align: center;
    margin-bottom: 30px;
    
    .logo-area {
      font-size: 28px;
      font-weight: 800;
      color: #409eff;
      letter-spacing: 2px;
      margin-bottom: 15px;
    }
    
    .title {
      font-size: 24px;
      color: #333;
      margin-bottom: 5px;
      font-weight: bold;
    }
    
    .subtitle {
      font-size: 14px;
      color: #999;
    }
  }

  /* 表单样式 */
  .login-form {
    width: 100%;
  }

  /* 标签页样式 */
  .login-tabs {
    margin-bottom: 20px;
    
    .el-tabs__header {
      margin-bottom: 20px;
    }
    
    .el-tabs__nav {
      width: 100%;
      justify-content: space-around;
    }
    
    .el-tabs__item {
      font-size: 16px;
      color: #666;
      font-weight: 500;
    }
    
    .el-tabs__item.is-active {
      color: var(--primary-color);
      font-weight: 600;
    }
  }
  
  /* 验证码样式 */
  .captcha-row {
    display: flex;
    align-items: center;
    width: 100%;
  }
  
  .captcha-img {
    width: 100px;
    height: 40px;
    cursor: pointer;
    border: 1px solid #dcdfe6;
    border-radius: 4px;
  }
  
  /* 表单选项样式 */
  .form-options {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 25px;
  }

  .submit-btn {
    width: 100%;
    height: 44px;
    font-size: 16px;
    border-radius: 8px;
    background: linear-gradient(45deg, #409eff, #36d1dc);
    border: none;
    color: #fff;
    cursor: pointer;
    transition: all 0.3s;
    
    &:hover {
      opacity: 0.9;
      transform: translateY(-2px);
      box-shadow: 0 4px 12px rgba(64, 158, 255, 0.4);
    }
  }

  .card-footer {
    text-align: center;
    margin-top: 25px;
    font-size: 14px;
    color: #666;
    
    .link {
      color: #409eff;
      cursor: pointer;
      font-weight: bold;
      margin-left: 5px;
      &:hover { text-decoration: underline; }
    }
  }
}
</style>