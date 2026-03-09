<template>
  <div class="order-container">
    <el-card shadow="never">
      <template #header>
        <div class="card-header">
          <span>商城订单管理</span>
        </div>
      </template>

      <el-table :data="orders" v-loading="loading" border stripe style="width: 100%">
        <el-table-column prop="orderNo" label="订单号" width="180" />
        <el-table-column label="金额" width="120">
          <template #default="{ row }">
            <span class="price">¥{{ row.totalAmount }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="phone" label="联系电话" width="120" />
        <el-table-column prop="address" label="取药/配送地址" show-overflow-tooltip />
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">{{ getStatusDesc(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="下单时间" width="180">
          <template #default="{ row }">
            {{ formatTime(row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="showDetail(row)">详情</el-button>
            <el-button v-if="row.status === 'PENDING'" link type="success" @click="handleConfirm(row)">确认</el-button>
            <el-button v-if="row.status === 'CONFIRMED'" link type="warning" @click="handleComplete(row)">完成配药</el-button>
            <el-button v-if="['PENDING', 'CONFIRMED'].includes(row.status)" link type="danger" @click="handleCancel(row)">取消</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 订单详情对话框 -->
    <el-dialog v-model="detailVisible" title="订单详情" width="600px">
      <div v-if="currentOrder" class="detail-content">
        <p><strong>订单号：</strong>{{ currentOrder.orderNo }}</p>
        <p><strong>联系方式：</strong>{{ currentOrder.phone }}</p>
        <p><strong>备注信息：</strong>{{ currentOrder.remark || '无' }}</p>
        
        <el-divider content-position="left">商品清单</el-divider>
        <el-table :data="orderItems" size="small" border stripe>
          <el-table-column prop="drugName" label="药品" />
          <el-table-column prop="specification" label="规格" width="120" />
          <el-table-column prop="price" label="单价" width="100" />
          <el-table-column prop="num" label="数量" width="80" />
          <el-table-column label="小计" width="100">
            <template #default="{ row }">
              ¥{{ (row.price * row.num).toFixed(2) }}
            </template>
          </el-table-column>
        </el-table>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import request from '@/utils/request'
import { ElMessage, ElMessageBox } from 'element-plus'
import dayjs from 'dayjs'

const orders = ref([])
const loading = ref(false)
const detailVisible = ref(false)
const currentOrder = ref(null)
const orderItems = ref([])

const loadOrders = async () => {
  loading.value = true
  try {
    const res = await request.get('/api/admin/customer-orders')
    orders.value = res.data
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

const getStatusType = (status) => {
  const map = { PENDING: 'warning', CONFIRMED: 'primary', COMPLETED: 'success', CANCELLED: 'info' }
  return map[status] || 'info'
}

const getStatusDesc = (status) => {
  const map = { PENDING: '待处理', CONFIRMED: '已确认', COMPLETED: '已完成', CANCELLED: '已取消' }
  return map[status] || status
}

const formatTime = (time) => dayjs(time).format('YYYY-MM-DD HH:mm:ss')

const showDetail = async (row) => {
  currentOrder.value = row
  try {
    const res = await request.get(`/api/admin/customer-orders/${row.id}`)
    orderItems.value = res.data.items
    detailVisible.value = true
  } catch (e) {
    console.error(e)
  }
}

const handleConfirm = (row) => {
  ElMessageBox.confirm('确定要确认该订单并开始处理吗？', '提示').then(async () => {
    await request.put(`/api/admin/customer-orders/${row.id}/confirm`)
    ElMessage.success('订单已确认')
    loadOrders()
  })
}

const handleComplete = (row) => {
  ElMessageBox.confirm('完成配药将自动扣减对应库存，确定已配好药品吗？', '确认完成').then(async () => {
    try {
      await request.put(`/api/admin/customer-orders/${row.id}/complete`)
      ElMessage.success('订单已完成，库存已更新')
      loadOrders()
    } catch (e) {
      ElMessage.error(e.response?.data?.message || '操作失败')
    }
  })
}

const handleCancel = (row) => {
  ElMessageBox.confirm('确定要取消该订单吗？', '警告', { type: 'warning' }).then(async () => {
    await request.put(`/api/admin/customer-orders/${row.id}/cancel`)
    ElMessage.success('订单已取消')
    loadOrders()
  })
}

onMounted(loadOrders)
</script>

<style scoped>
.order-container {
  padding: 10px;
}
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.price {
  color: #f56c6c;
  font-weight: bold;
}
.detail-content p {
  margin: 8px 0;
  line-height: 1.6;
}
</style>
