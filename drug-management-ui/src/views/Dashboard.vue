<template>
  <div class="dashboard-container">
    <el-row :gutter="20">
      <el-col :span="6" v-for="item in stats" :key="item.title">
        <el-card shadow="hover" :body-style="{ padding: '20px' }">
          <div class="stat-card">
            <el-icon :size="40" :color="item.color"><component :is="item.icon" /></el-icon>
            <div class="stat-info">
              <div class="stat-title">{{ item.title }}</div>
              <div class="stat-value">{{ item.value }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" class="mt-20">
      <el-col :span="16">
        <el-card header="销售利润趋势">
          <div style="height: 300px; display: flex; align-items: center; justify-content: center; color: #909399;">
            图表组件占位 (等待 ECharts 集成)
          </div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card header="即将过期药品">
          <el-table :data="expiryWarningData" style="width: 100%">
            <el-table-column prop="name" label="药品名称" />
            <el-table-column prop="days" label="剩余天数">
              <template #default="scope">
                <el-tag :type="scope.row.days < 30 ? 'danger' : 'warning'">{{ scope.row.days }}天</el-tag>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import request from '@/utils/request'
import dayjs from 'dayjs'

const stats = ref([
  { title: '今日销售额', value: '加载中...', icon: 'Money', color: '#67c23a' },
  { title: '今日订单', value: '-', icon: 'Ticket', color: '#409eff' },
  { title: '待收调拨', value: '-', icon: 'Van', color: '#e6a23c' },
  { title: '库存预警', value: '-', icon: 'Warning', color: '#f56c6c' }
])

const expiryWarningData = ref([])

const loadDashboard = async () => {
  try {
    // 获取财务概览
    const finRes = await request.get('/api/financial/summary')
    stats.value[0].value = '￥' + (finRes.data.totalSales || 0)

    // 获取待接收调拨数
    const tfRes = await request.get('/api/transfer/list', { params: { status: 'PENDING' } })
    stats.value[2].value = tfRes.data.length + ''

    // 获取库存列表，统计库存预警（库存 < 10）和即将过期
    const invRes = await request.get('/api/inventory/list')
    const inventoryList = invRes.data || []
    const lowStock = inventoryList.filter(i => i.stockNum < 10)
    stats.value[3].value = lowStock.length + ''

    // 即将过期药品（90天内）
    expiryWarningData.value = inventoryList
      .map(item => ({
        name: item.drugName,
        days: dayjs(item.expiryDate).diff(dayjs(), 'day')
      }))
      .filter(item => item.days > 0 && item.days <= 90)
      .sort((a, b) => a.days - b.days)
      .slice(0, 10)
  } catch (error) {
    console.error('加载首页数据失败', error)
  }
}

onMounted(() => {
  loadDashboard()
})
</script>

<style scoped>
.mt-20 {
  margin-top: 20px;
}

.stat-card {
  display: flex;
  align-items: center;
  gap: 20px;
}

.stat-title {
  color: #909399;
  font-size: 14px;
}

.stat-value {
  font-size: 24px;
  font-weight: bold;
  color: #303133;
  margin-top: 4px;
}
</style>
