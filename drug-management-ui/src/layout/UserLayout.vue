<template>
  <div class="user-layout">
    <!-- 顶部导航 -->
    <el-header class="shop-header">
      <div class="header-content">
        <div class="logo" @click="router.push('/shop')">
          <el-icon :size="28" color="#409eff"><FirstAidKit /></el-icon>
          <span class="logo-text">智慧药店</span>
        </div>
        <div class="nav-links">
          <router-link to="/shop" class="nav-link">首页</router-link>
          <router-link to="/shop/search" class="nav-link">药品搜索</router-link>
          <router-link to="/shop/cart" class="nav-link">
            <el-badge :value="cartCount" :hidden="cartCount === 0" type="danger">
              <el-icon :size="18"><ShoppingCart /></el-icon> 购物车
            </el-badge>
          </router-link>
        </div>
        <div class="user-area">
          <template v-if="isLoggedIn">
            <el-dropdown @command="handleCommand">
              <span class="user-info">
                <el-avatar :size="30" src="https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png" />
                {{ displayName }}
              </span>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="orders">我的订单</el-dropdown-item>
                  <el-dropdown-item command="profile">个人中心</el-dropdown-item>
                  <el-dropdown-item command="admin">管理后台</el-dropdown-item>
                  <el-dropdown-item command="logout" divided>退出登录</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </template>
          <template v-else>
            <el-button type="primary" size="small" @click="router.push('/login')">登录</el-button>
            <el-button size="small" @click="router.push('/register')">注册</el-button>
          </template>
        </div>
      </div>
    </el-header>

    <!-- 主体内容 -->
    <el-main class="shop-main">
      <router-view />
    </el-main>

    <!-- 底部 -->
    <el-footer class="shop-footer">
      <p>© 2026 智慧药店管理系统 · 用药安全，健康生活</p>
    </el-footer>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'

const router = useRouter()

const isLoggedIn = computed(() => !!localStorage.getItem('token'))
const displayName = computed(() => localStorage.getItem('realName') || localStorage.getItem('username') || '用户')

const cartCount = computed(() => {
  try {
    const cart = JSON.parse(localStorage.getItem('shopCart') || '[]')
    return cart.reduce((sum, item) => sum + item.num, 0)
  } catch { return 0 }
})

const handleCommand = (cmd) => {
  if (cmd === 'orders') router.push('/shop/orders')
  else if (cmd === 'profile') router.push('/shop/profile')
  else if (cmd === 'admin') router.push('/dashboard')
  else if (cmd === 'logout') {
    localStorage.removeItem('token')
    localStorage.removeItem('username')
    localStorage.removeItem('realName')
    ElMessage.success('已退出登录')
    router.push('/shop')
  }
}
</script>

<style scoped>
.user-layout {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  background-color: #f5f5f5;
}

.shop-header {
  background: #fff;
  box-shadow: 0 2px 8px rgba(0,0,0,0.08);
  padding: 0;
  height: 60px;
  position: sticky;
  top: 0;
  z-index: 100;
}

.header-content {
  max-width: 1200px;
  margin: 0 auto;
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 20px;
}

.logo {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
}

.logo-text {
  font-size: 20px;
  font-weight: bold;
  color: #303133;
}

.nav-links {
  display: flex;
  gap: 30px;
  align-items: center;
}

.nav-link {
  text-decoration: none;
  color: #606266;
  font-size: 15px;
  transition: color 0.3s;
}

.nav-link:hover, .nav-link.router-link-active {
  color: #409eff;
}

.user-area {
  display: flex;
  align-items: center;
  gap: 10px;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  color: #606266;
}

.shop-main {
  flex: 1;
  max-width: 1200px;
  width: 100%;
  margin: 0 auto;
  padding: 20px;
}

.shop-footer {
  background: #303133;
  color: #909399;
  text-align: center;
  padding: 20px;
  font-size: 13px;
}
</style>
