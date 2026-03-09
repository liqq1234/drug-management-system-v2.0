<template>
  <div class="shop-register-container">
    <div class="shop-register-card">
      <div class="shop-register-header">
        <el-icon :size="44" color="#67c23a"><FirstAidKit /></el-icon>
        <h2>智慧药店 · 用户注册</h2>
        <p>注册成为会员，享受便捷购药</p>
      </div>
      <el-form ref="formRef" :model="registerForm" :rules="rules" class="shop-register-form">
        <el-form-item prop="username">
          <el-input
            v-model="registerForm.username"
            prefix-icon="User"
            placeholder="请输入用户名"
            size="large"
          />
        </el-form-item>
        <el-form-item prop="realName">
          <el-input
            v-model="registerForm.realName"
            prefix-icon="UserFilled"
            placeholder="请输入真实姓名"
            size="large"
          />
        </el-form-item>
        <el-form-item prop="password">
          <el-input
            v-model="registerForm.password"
            prefix-icon="Lock"
            type="password"
            placeholder="请输入密码"
            size="large"
            show-password
          />
        </el-form-item>
        <el-form-item prop="confirmPassword">
          <el-input
            v-model="registerForm.confirmPassword"
            prefix-icon="Lock"
            type="password"
            placeholder="请再次确认密码"
            size="large"
            show-password
            @keyup.enter="handleRegister"
          />
        </el-form-item>
        <el-form-item>
          <el-button
            type="success"
            size="large"
            class="register-btn"
            :loading="loading"
            @click="handleRegister"
          >
            注 册
          </el-button>
        </el-form-item>
        <div class="link-row">
          <span>已有账号？<el-link type="success" @click="router.push('/shop/login')">返回登录</el-link></span>
          <el-link type="info" @click="router.push('/register')">管理端注册 →</el-link>
        </div>
      </el-form>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import request from '@/utils/request'

const router = useRouter()
const formRef = ref(null)
const loading = ref(false)

const registerForm = reactive({
  username: '',
  realName: '',
  password: '',
  confirmPassword: ''
})

const validateConfirmPassword = (rule, value, callback) => {
  if (value !== registerForm.password) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

const rules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '用户名长度为 3-20 个字符', trigger: 'blur' }
  ],
  realName: [{ required: true, message: '请输入真实姓名', trigger: 'blur' }],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, message: '密码长度不能少于 6 位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请再次确认密码', trigger: 'blur' },
    { validator: validateConfirmPassword, trigger: 'blur' }
  ]
}

const handleRegister = async () => {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (valid) {
      loading.value = true
      try {
        await request.post('/api/auth/register', {
          username: registerForm.username,
          password: registerForm.password,
          realName: registerForm.realName,
          role: 'CUSTOMER'
        })
        ElMessage.success('注册成功，请登录')
        router.push('/shop/login')
      } catch (error) {
        ElMessage.error(error.response?.data?.message || '注册失败')
      } finally {
        loading.value = false
      }
    }
  })
}
</script>

<style scoped>
.shop-register-container {
  height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background-color: #fdfdfd;
  background-image: radial-gradient(#dcfce7 1.5px, transparent 1.5px);
  background-size: 30px 30px;
}

.shop-register-card {
  width: 420px;
  padding: 40px;
  background: #fff;
  border-radius: 24px;
  box-shadow: 0 20px 50px rgba(0, 0, 0, 0.08), 0 10px 20px rgba(0, 0, 0, 0.04);
  border: 1px solid rgba(255, 255, 255, 0.8);
}

.shop-register-header {
  text-align: center;
  margin-bottom: 30px;
}

.shop-register-header h2 {
  margin: 12px 0 4px;
  color: #303133;
  font-size: 22px;
}

.shop-register-header p {
  margin: 0;
  color: #909399;
  font-size: 13px;
}

.register-btn {
  width: 100%;
}

.link-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 14px;
  color: #909399;
}
</style>
