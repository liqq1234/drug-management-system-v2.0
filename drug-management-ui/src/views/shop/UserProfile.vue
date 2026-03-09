<template>
  <div class="user-profile">
    <el-page-header @back="router.back()" title="返回" content="个人中心" />

    <el-row :gutter="20" class="profile-content">
      <el-col :span="8">
        <el-card class="profile-card">
          <div class="avatar-section">
            <el-avatar :size="80" src="https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png" />
            <h3>{{ displayName }}</h3>
            <p class="username">@{{ username }}</p>
          </div>
          <el-divider />
          <div class="menu-list">
            <div class="menu-item" @click="router.push('/shop/orders')">
              <el-icon><Document /></el-icon>
              <span>我的订单</span>
              <el-icon class="arrow"><ArrowRight /></el-icon>
            </div>
            <div class="menu-item" @click="router.push('/shop/cart')">
              <el-icon><ShoppingCart /></el-icon>
              <span>购物车</span>
              <el-icon class="arrow"><ArrowRight /></el-icon>
            </div>
            <div class="menu-item" @click="router.push('/shop')">
              <el-icon><HomeFilled /></el-icon>
              <span>药品商城</span>
              <el-icon class="arrow"><ArrowRight /></el-icon>
            </div>
          </div>
        </el-card>
      </el-col>

      <el-col :span="16">
        <el-card>
          <template #header>
            <span>基本信息</span>
          </template>
          <el-form label-width="100px">
            <el-form-item label="用户名">
              <el-input :value="username" disabled />
            </el-form-item>
            <el-form-item label="真实姓名">
              <el-input :value="displayName" disabled />
            </el-form-item>
          </el-form>
        </el-card>

        <el-card class="mt-20">
          <template #header>
            <span>最近订单</span>
          </template>
          <el-table :data="recentOrders" style="width: 100%" empty-text="暂无订单" v-loading="loading">
            <el-table-column prop="orderNo" label="订单号" />
            <el-table-column prop="totalAmount" label="金额" width="100">
              <template #default="{ row }">
                <span style="color: #f56c6c; font-weight: bold">¥{{ row.totalAmount }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="status" label="状态" width="100">
              <template #default="{ row }">
                <el-tag :type="statusType(row.status)" size="small">{{ statusLabel(row.status) }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="createTime" label="时间" width="170" />
          </el-table>
          <div class="view-all" v-if="recentOrders.length > 0">
            <el-button text type="primary" @click="router.push('/shop/orders')">查看全部订单 →</el-button>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import request from '@/utils/request'

const router = useRouter()
const username = computed(() => localStorage.getItem('username') || '')
const displayName = computed(() => localStorage.getItem('realName') || localStorage.getItem('username') || '用户')
const recentOrders = ref([])
const loading = ref(false)

const statusLabel = (s) => {
  const map = { PENDING: '待处理', CONFIRMED: '已确认', COMPLETED: '已完成', CANCELLED: '已取消' }
  return map[s] || s
}

const statusType = (s) => {
  const map = { PENDING: 'warning', CONFIRMED: 'primary', COMPLETED: 'success', CANCELLED: 'info' }
  return map[s] || ''
}

const loadRecentOrders = async () => {
  loading.value = true
  try {
    const res = await request.get('/api/shop/orders')
    recentOrders.value = (res.data || []).slice(0, 5)
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  if (!localStorage.getItem('token')) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }
  loadRecentOrders()
})
</script>

<style scoped>
.profile-content {
  margin-top: 20px;
}

.profile-card {
  text-align: center;
}

.avatar-section h3 {
  margin: 12px 0 4px;
  color: #303133;
}

.username {
  color: #909399;
  font-size: 13px;
}

.menu-list {
  text-align: left;
}

.menu-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 12px 8px;
  cursor: pointer;
  border-radius: 6px;
  transition: background 0.2s;
  color: #606266;
}

.menu-item:hover {
  background: #f5f7fa;
  color: #409eff;
}

.menu-item .arrow {
  margin-left: auto;
}

.mt-20 {
  margin-top: 20px;
}

.view-all {
  text-align: center;
  padding: 12px;
}
</style>
