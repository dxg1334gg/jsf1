<template>
  <div class="profile-container">
    <el-row :gutter="20">
      <el-col :span="8">
        <el-card>
          <div class="user-info">
            <el-avatar :size="100" :src="userInfo.avatar">
              {{ userInfo.realName?.charAt(0) || 'U' }}
            </el-avatar>
            <h3>{{ userInfo.realName }}</h3>
            <p>{{ getRoleText(userInfo.role) }}</p>
            <el-upload
              class="avatar-upload"
              :action="uploadUrl"
              :show-file-list="false"
              :on-success="handleAvatarSuccess"
              :on-error="handleUploadError"
              :before-upload="beforeUpload"
              :headers="uploadHeaders"
              accept="image/*"
            >
              <el-button type="primary" link>更换头像</el-button>
            </el-upload>
          </div>
        </el-card>
      </el-col>
      
      <el-col :span="16">
        <el-card>
          <el-tabs v-model="activeTab">
            <el-tab-pane label="基本信息" name="info">
              <el-form ref="infoFormRef" :model="infoForm" :rules="infoRules" label-width="100px">
                <el-form-item label="用户名">
                  <el-input v-model="userInfo.username" disabled />
                </el-form-item>
                <el-form-item label="姓名" prop="realName">
                  <el-input v-model="infoForm.realName" />
                </el-form-item>
                <el-form-item label="手机号" prop="phone">
                  <el-input v-model="infoForm.phone" />
                </el-form-item>
                <el-form-item label="邮箱" prop="email">
                  <el-input v-model="infoForm.email" />
                </el-form-item>
                <el-form-item>
                  <el-button type="primary" @click="handleUpdateInfo">保存修改</el-button>
                </el-form-item>
              </el-form>
            </el-tab-pane>
            
            <el-tab-pane label="修改密码" name="password">
              <el-form ref="passwordFormRef" :model="passwordForm" :rules="passwordRules" label-width="100px">
                <el-form-item label="原密码" prop="oldPassword">
                  <el-input v-model="passwordForm.oldPassword" type="password" show-password />
                </el-form-item>
                <el-form-item label="新密码" prop="newPassword">
                  <el-input v-model="passwordForm.newPassword" type="password" show-password />
                </el-form-item>
                <el-form-item label="确认密码" prop="confirmPassword">
                  <el-input v-model="passwordForm.confirmPassword" type="password" show-password />
                </el-form-item>
                <el-form-item>
                  <el-button type="primary" @click="handleUpdatePassword">修改密码</el-button>
                </el-form-item>
              </el-form>
            </el-tab-pane>
          </el-tabs>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { updateUser, updatePassword } from '@/api/user'
import { getRoleText } from '@/utils/format'
import { useUserStore } from '@/store/user'

const userStore = useUserStore()
const userInfo = ref({ ...userStore.userInfo })

const activeTab = ref('info')
const uploadUrl = '/api/file/upload'

const uploadHeaders = computed(() => ({
  Authorization: `Bearer ${userStore.token}`
}))

const infoFormRef = ref(null)
const infoForm = reactive({
  realName: '',
  phone: '',
  email: ''
})

const infoRules = {
  realName: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ]
}

const passwordFormRef = ref(null)
const passwordForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

const validateConfirmPassword = (rule, value, callback) => {
  if (value !== passwordForm.newPassword) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

const passwordRules = {
  oldPassword: [{ required: true, message: '请输入原密码', trigger: 'blur' }],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, message: '密码长度不能少于6位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认新密码', trigger: 'blur' },
    { validator: validateConfirmPassword, trigger: 'blur' }
  ]
}

const initInfoForm = () => {
  infoForm.realName = userInfo.value.realName
  infoForm.phone = userInfo.value.phone
  infoForm.email = userInfo.value.email
}

const handleAvatarSuccess = async (res) => {
  if (res.code === 200) {
    try {
      await updateUser({
        id: userInfo.value.id,
        avatar: res.data.url
      })
      userInfo.value.avatar = res.data.url
      userStore.setUserInfo(userInfo.value)
      ElMessage.success('头像更新成功')
    } catch (error) {
      console.error(error)
    }
  } else {
    ElMessage.error(res.message || '上传失败')
  }
}

const beforeUpload = (file) => {
  const isImage = file.type.startsWith('image/')
  const isLt2M = file.size / 1024 / 1024 < 2
  
  if (!isImage) {
    ElMessage.error('只能上传图片文件!')
    return false
  }
  if (!isLt2M) {
    ElMessage.error('图片大小不能超过 2MB!')
    return false
  }
  return true
}

const handleUploadError = (error) => {
  console.error('上传错误:', error)
  ElMessage.error('文件上传失败，请重试')
}

const handleUpdateInfo = async () => {
  if (!infoFormRef.value) return
  
  await infoFormRef.value.validate(async (valid) => {
    if (valid) {
      try {
        await updateUser({
          id: userInfo.value.id,
          realName: infoForm.realName,
          phone: infoForm.phone,
          email: infoForm.email
        })
        userInfo.value.realName = infoForm.realName
        userInfo.value.phone = infoForm.phone
        userInfo.value.email = infoForm.email
        userStore.setUserInfo(userInfo.value)
        ElMessage.success('修改成功')
      } catch (error) {
        console.error(error)
      }
    }
  })
}

const handleUpdatePassword = async () => {
  if (!passwordFormRef.value) return
  
  await passwordFormRef.value.validate(async (valid) => {
    if (valid) {
      try {
        await updatePassword(userInfo.value.id, passwordForm.oldPassword, passwordForm.newPassword)
        ElMessage.success('密码修改成功')
        passwordForm.oldPassword = ''
        passwordForm.newPassword = ''
        passwordForm.confirmPassword = ''
      } catch (error) {
        console.error(error)
      }
    }
  })
}

onMounted(() => {
  initInfoForm()
})
</script>

<style lang="scss" scoped>
.profile-container {
  .user-info {
    text-align: center;
    padding: 20px 0;
    
    .el-avatar {
      margin-bottom: 15px;
    }
    
    h3 {
      margin: 0 0 5px;
      color: #333;
    }
    
    p {
      margin: 0 0 15px;
      color: #999;
    }
    
    .avatar-upload {
      display: inline-block;
    }
  }
}
</style>
