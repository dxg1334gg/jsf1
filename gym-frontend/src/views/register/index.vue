<template>
  <div class="register-container">
    <div class="register-bg">
      <div class="bg-shape shape1"></div>
      <div class="bg-shape shape2"></div>
      <div class="bg-shape shape3"></div>
    </div>
    <div class="register-card">
      <div class="register-header">
        <div class="logo">
          <el-icon :size="40"><Trophy /></el-icon>
        </div>
        <h1>会员注册</h1>
        <p>加入我们，开启健身之旅</p>
      </div>
      
      <el-form ref="formRef" :model="form" :rules="rules" class="register-form">
        <el-form-item prop="username">
          <el-input 
            v-model="form.username" 
            placeholder="请输入用户名"
            :prefix-icon="User"
            size="large"
          />
        </el-form-item>
        
        <el-form-item prop="realName">
          <el-input 
            v-model="form.realName" 
            placeholder="请输入真实姓名"
            :prefix-icon="UserFilled"
            size="large"
          />
        </el-form-item>
        
        <el-form-item prop="phone">
          <el-input 
            v-model="form.phone" 
            placeholder="请输入手机号"
            :prefix-icon="Phone"
            size="large"
          />
        </el-form-item>
        
        <el-form-item prop="email">
          <el-input 
            v-model="form.email" 
            placeholder="请输入邮箱（选填）"
            :prefix-icon="Message"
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
          />
        </el-form-item>
        
        <el-form-item prop="confirmPassword">
          <el-input 
            v-model="form.confirmPassword" 
            type="password"
            placeholder="请确认密码"
            :prefix-icon="Lock"
            size="large"
            show-password
            @keyup.enter="handleRegister"
          />
        </el-form-item>
        
        <el-form-item>
          <el-button 
            type="primary" 
            size="large" 
            :loading="loading"
            class="register-btn"
            @click="handleRegister"
          >
            注 册
          </el-button>
        </el-form-item>
        
        <div class="register-footer">
          <span>已有账号？</span>
          <router-link to="/login">立即登录</router-link>
        </div>
      </el-form>
    </div>
    
    <div class="copyright">
      <p>© 2024 健身房管理系统 All Rights Reserved</p>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { User, UserFilled, Lock, Phone, Message, Trophy } from '@element-plus/icons-vue'
import { register } from '@/api/auth'
import { useUserStore } from '@/store/user'

const router = useRouter()
const userStore = useUserStore()

const formRef = ref(null)
const loading = ref(false)

const form = reactive({
  username: '',
  realName: '',
  phone: '',
  email: '',
  password: '',
  confirmPassword: ''
})

const validatePhone = (rule, value, callback) => {
  if (!value) {
    callback(new Error('请输入手机号'))
  } else if (!/^1[3-9]\d{9}$/.test(value)) {
    callback(new Error('请输入正确的手机号'))
  } else {
    callback()
  }
}

const validatePassword = (rule, value, callback) => {
  if (!value) {
    callback(new Error('请输入密码'))
  } else if (value.length < 6) {
    callback(new Error('密码长度不能少于6位'))
  } else {
    callback()
  }
}

const validateConfirmPassword = (rule, value, callback) => {
  if (!value) {
    callback(new Error('请确认密码'))
  } else if (value !== form.password) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

const rules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '用户名长度为3-20个字符', trigger: 'blur' }
  ],
  realName: [
    { required: true, message: '请输入真实姓名', trigger: 'blur' }
  ],
  phone: [
    { required: true, validator: validatePhone, trigger: 'blur' }
  ],
  email: [
    { type: 'email', message: '请输入正确的邮箱地址', trigger: 'blur' }
  ],
  password: [
    { required: true, validator: validatePassword, trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, validator: validateConfirmPassword, trigger: 'blur' }
  ]
}

const handleRegister = async () => {
  if (!formRef.value) return
  
  await formRef.value.validate(async (valid) => {
    if (valid) {
      loading.value = true
      try {
        const res = await register({
          username: form.username,
          realName: form.realName,
          phone: form.phone,
          email: form.email,
          password: form.password
        })
        
        userStore.setToken(res.data.token)
        userStore.setUserInfo(res.data)
        
        ElMessage.success('注册成功')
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
.register-container {
  min-height: 100vh;
  display: flex;
  justify-content: center;
  align-items: center;
  background: linear-gradient(135deg, #1a1a2e 0%, #16213e 50%, #0f3460 100%);
  position: relative;
  overflow: hidden;
  padding: 40px 0;
}

.register-bg {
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

.register-card {
  width: 480px;
  background: rgba(255, 255, 255, 0.95);
  border-radius: 20px;
  padding: 50px 45px;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.3);
  position: relative;
  z-index: 10;
  backdrop-filter: blur(10px);
}

.register-header {
  text-align: center;
  margin-bottom: 35px;
  
  .logo {
    width: 90px;
    height: 90px;
    background: linear-gradient(135deg, #11998e 0%, #38ef7d 100%);
    border-radius: 50%;
    display: flex;
    align-items: center;
    justify-content: center;
    margin: 0 auto 24px;
    color: #fff;
    box-shadow: 0 10px 30px rgba(17, 153, 142, 0.4);
    
    .el-icon {
      font-size: 42px;
    }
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
  }
}

.register-form {
  .el-form-item {
    margin-bottom: 24px;
  }
  
  :deep(.el-input__inner) {
    font-size: 16px !important;
    height: 52px !important;
    line-height: 52px !important;
  }
  
  :deep(.el-input__prefix) {
    font-size: 18px;
  }
  
  :deep(.el-form-item__label) {
    font-size: 16px !important;
  }
  
  .register-btn {
    width: 100%;
    height: 54px;
    font-size: 18px !important;
    background: linear-gradient(135deg, #11998e 0%, #38ef7d 100%);
    border: none;
    border-radius: 10px;
    letter-spacing: 6px;
    
    &:hover {
      opacity: 0.9;
    }
  }
}

.register-footer {
  text-align: center;
  margin-top: 24px;
  
  span {
    color: #999;
    font-size: 16px;
  }
  
  a {
    color: #11998e;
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
    color: rgba(255, 255, 255, 0.5);
    font-size: 14px;
  }
}

:deep(.el-input__wrapper) {
  border-radius: 10px;
  padding: 0 18px;
  height: 52px;
}

:deep(.el-form-item__error) {
  font-size: 13px;
}
</style>
