<template>
  <div class="shop-login-container">
    <div class="shop-login-card">
      <div class="shop-login-header">
        <el-icon :size="44" color="#67c23a"><FirstAidKit /></el-icon>
        <h2>智慧药店 · 用户登录</h2>
        <p>在线购药，安心便捷</p>
      </div>
      <el-form ref="formRef" :model="loginForm" :rules="rules" class="shop-login-form">
        <el-form-item prop="username">
          <el-input
            v-model="loginForm.username"
            prefix-icon="User"
            placeholder="请输入用户名"
            size="large"
          />
        </el-form-item>
        <el-form-item prop="password">
          <el-input
            v-model="loginForm.password"
            prefix-icon="Lock"
            type="password"
            placeholder="请输入密码"
            size="large"
            show-password
            @keyup.enter="handleLogin"
          />
        </el-form-item>
        <el-form-item>
          <el-button
            type="success"
            size="large"
            class="login-btn"
            :loading="loading"
            @click="handleLogin"
          >
            登 录
          </el-button>
        </el-form-item>
        <div class="link-row">
          <span>还没有账号？<el-link type="success" @click="router.push('/shop/register')">立即注册</el-link></span>
          <el-link type="info" @click="router.push('/login')">管理端登录 →</el-link>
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

const loginForm = reactive({
  username: '',
  password: ''
})

const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

const handleLogin = async () => {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (valid) {
      loading.value = true
      try {
        const res = await request.post('/api/auth/login', loginForm)
        if (res.data.role !== 'CUSTOMER') {
          ElMessage.error('该账号不是用户端账号，请前往管理端登录')
          return
        }
        localStorage.setItem('token', res.data.token)
        localStorage.setItem('username', res.data.username)
        localStorage.setItem('realName', res.data.realName || '')
        localStorage.setItem('role', res.data.role)
        ElMessage.success('登录成功')
        router.push('/shop')
      } catch (error) {
        ElMessage.error(error.response?.data?.message || '用户名或密码错误')
      } finally {
        loading.value = false
      }
    }
  })
}
</script>

<style scoped>
.shop-login-container {
  height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background-color: #fdfdfd;
  background-image: radial-gradient(#dcfce7 1.5px, transparent 1.5px);
  background-size: 30px 30px;
}

.shop-login-card {
  width: 420px;
  padding: 40px;
  background: #fff;
  border-radius: 24px;
  box-shadow: 0 20px 50px rgba(0, 0, 0, 0.08), 0 10px 20px rgba(0, 0, 0, 0.04);
  border: 1px solid rgba(255, 255, 255, 0.8);
}

.shop-login-header {
  text-align: center;
  margin-bottom: 30px;
}

.shop-login-header h2 {
  margin: 12px 0 4px;
  color: #303133;
  font-size: 22px;
}

.shop-login-header p {
  margin: 0;
  color: #909399;
  font-size: 13px;
}

.login-btn {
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
