<template>
  <div class="login-container">
    <div class="login-bg">
      <div class="bg-shape shape1"></div>
      <div class="bg-shape shape2"></div>
      <div class="bg-shape shape3"></div>
    </div>
    <div class="login-card">
      <div class="login-header">
        <div class="logo">
          <el-icon :size="40"><Trophy /></el-icon>
        </div>
        <h1>健身房管理系统</h1>
        <p>Gym Management System</p>
      </div>
      
      <el-form ref="formRef" :model="form" :rules="rules" class="login-form">
        <el-form-item prop="username">
          <el-input 
            v-model="form.username" 
            placeholder="请输入用户名"
            :prefix-icon="User"
            size="large"
          />
        </el-form-item>
        
        <el-form-item prop="password">
          <el-input 
            v-model="form.password" 
            type="password"
            placeholder="请输入密码"
            :prefix-icon="Lock"
            size="large"
            show-password
            @keyup.enter="handleLogin"
          />
        </el-form-item>
        
        <el-form-item prop="role">
          <el-select v-model="form.role" placeholder="请选择角色" size="large" style="width: 100%">
            <el-option label="管理员" value="admin" />
            <el-option label="前台员工" value="staff" />
            <el-option label="教练" value="coach" />
            <el-option label="会员" value="member" />
          </el-select>
        </el-form-item>
        
        <el-form-item>
          <el-checkbox v-model="rememberMe">记住密码</el-checkbox>
        </el-form-item>
        
        <el-form-item>
          <el-button 
            type="primary" 
            size="large" 
            :loading="loading"
            class="login-btn"
            @click="handleLogin"
          >
            登 录
          </el-button>
        </el-form-item>
        
        <div class="login-footer">
          <span>还没有账号？</span>
          <router-link to="/register">立即注册</router-link>
        </div>
      </el-form>
    </div>
    
    <div class="copyright">
      <p>© 2024 健身房管理系统 All Rights Reserved</p>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { User, Lock, Trophy } from '@element-plus/icons-vue'
import { login } from '@/api/auth'
import { useUserStore } from '@/store/user'

const router = useRouter()
const userStore = useUserStore()

const formRef = ref(null)
const loading = ref(false)
const rememberMe = ref(false)

const form = reactive({
  username: '',
  password: '',
  role: ''
})

const rules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' }
  ],
  role: [
    { required: true, message: '请选择角色', trigger: 'change' }
  ]
}

onMounted(() => {
  const savedUsername = localStorage.getItem('rememberedUsername')
  const savedPassword = localStorage.getItem('rememberedPassword')
  const savedRole = localStorage.getItem('rememberedRole')
  
  if (savedUsername) {
    form.username = savedUsername
    rememberMe.value = true
  }
  if (savedPassword) {
    form.password = savedPassword
  }
  if (savedRole) {
    form.role = savedRole
  }
})

const handleLogin = async () => {
  if (!formRef.value) return
  
  await formRef.value.validate(async (valid) => {
    if (valid) {
      loading.value = true
      try {
        const res = await login(form)
        
        if (rememberMe.value) {
          localStorage.setItem('rememberedUsername', form.username)
          localStorage.setItem('rememberedPassword', form.password)
          localStorage.setItem('rememberedRole', form.role)
        } else {
          localStorage.removeItem('rememberedUsername')
          localStorage.removeItem('rememberedPassword')
          localStorage.removeItem('rememberedRole')
        }
        
        userStore.setToken(res.data.token)
        userStore.setUserInfo(res.data)
        
        ElMessage.success('登录成功')
        router.push('/dashboard')
      } catch (error) {
        console.error(error)
      } finally {
        loading.value = false
      }
    }
  })
}
</script>

<style lang="scss" scoped>
.login-container {
  min-height: 100vh;
  display: flex;
  justify-content: center;
  align-items: center;
  background: linear-gradient(135deg, #f5f7fa 0%, #e9ecef 50%, #dee2e6 100%);
  position: relative;
  overflow: hidden;
}

.login-bg {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  pointer-events: none;
  
  .bg-shape {
    position: absolute;
    border-radius: 50%;
    opacity: 0.1;
  }
  
  .shape1 {
    width: 600px;
    height: 600px;
    background: linear-gradient(45deg, #00b4db, #0083b0);
    top: -200px;
    right: -200px;
    animation: float 8s ease-in-out infinite;
  }
  
  .shape2 {
    width: 400px;
    height: 400px;
    background: linear-gradient(45deg, #11998e, #38ef7d);
    bottom: -100px;
    left: -100px;
    animation: float 10s ease-in-out infinite;
  }
  
  .shape3 {
    width: 300px;
    height: 300px;
    background: linear-gradient(45deg, #fc4a1a, #f7b733);
    top: 50%;
    left: 50%;
    transform: translate(-50%, -50%);
    animation: float 12s ease-in-out infinite;
  }
}

@keyframes float {
  0%, 100% {
    transform: translateY(0) rotate(0deg);
  }
  50% {
    transform: translateY(-30px) rotate(10deg);
  }
}

.login-card {
  width: 480px;
  background: #ffffff;
  border-radius: 20px;
  padding: 50px 45px;
  box-shadow: 0 10px 40px rgba(0, 0, 0, 0.1);
  position: relative;
  z-index: 10;
  border: 1px solid #e9ecef;
}

.login-header {
  text-align: center;
  margin-bottom: 45px;
  
  .logo {
    width: 90px;
    height: 90px;
    background: linear-gradient(135deg, #007bff 0%, #0069d9 100%);
    border-radius: 50%;
    display: flex;
    align-items: center;
    justify-content: center;
    margin: 0 auto 24px;
    color: #fff;
    box-shadow: 0 8px 24px rgba(0, 123, 255, 0.3);
  }
  
  h1 {
    font-size: 28px;
    color: #333;
    margin-bottom: 10px;
    font-weight: 600;
  }
  
  p {
    font-size: 16px;
    color: #999;
    letter-spacing: 2px;
  }
}

.login-form {
  .el-form-item {
    margin-bottom: 28px;
  }
  
  :deep(.el-input__inner) {
    font-size: 16px !important;
    height: 52px !important;
    line-height: 52px !important;
  }
  
  :deep(.el-input__prefix) {
    font-size: 18px;
  }
  
  :deep(.el-select .el-input__inner) {
    font-size: 16px !important;
  }
  
  :deep(.el-checkbox__label) {
    font-size: 15px !important;
  }
  
  .login-btn {
    width: 100%;
    height: 54px;
    font-size: 18px !important;
    background: linear-gradient(135deg, #007bff 0%, #0069d9 100%);
    border: none;
    border-radius: 10px;
    letter-spacing: 6px;
    
    &:hover {
      opacity: 0.9;
    }
  }
}

.login-footer {
  text-align: center;
  margin-top: 24px;
  
  span {
    color: #999;
    font-size: 16px;
  }
  
  a {
    color: #007bff;
    font-size: 16px;
    margin-left: 5px;
    text-decoration: none;
    
    &:hover {
      text-decoration: underline;
    }
  }
}

.copyright {
  position: absolute;
  bottom: 24px;
  left: 0;
  right: 0;
  text-align: center;
  
  p {
    color: rgba(73, 80, 87, 0.6);
    font-size: 14px;
  }
}

:deep(.el-input__wrapper) {
  border-radius: 10px;
  padding: 0 18px;
  height: 52px;
}

:deep(.el-select .el-input__wrapper) {
  border-radius: 10px;
}

:deep(.el-form-item__error) {
  font-size: 13px;
}
</style>
