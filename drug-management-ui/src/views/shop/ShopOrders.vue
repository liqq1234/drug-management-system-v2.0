<template>
  <div class="shop-orders">
    <el-page-header @back="router.back()" title="返回" content="我的订单" />

    <el-card class="orders-card" v-loading="loading">
      <el-table :data="orders" style="width: 100%" empty-text="暂无订单">
        <el-table-column prop="orderNo" label="订单号" width="200" />
        <el-table-column prop="totalAmount" label="金额" width="120">
          <template #default="{ row }">
            <span class="price-text">¥{{ row.totalAmount }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="120">
          <template #default="{ row }">
            <el-tag :type="statusType(row.status)">{{ statusLabel(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="phone" label="联系电话" width="140" />
        <el-table-column prop="address" label="取药方式" min-width="160" />
        <el-table-column prop="createTime" label="下单时间" width="180" />
        <el-table-column label="操作" width="100">
          <template #default="{ row }">
            <el-button type="primary" size="small" text @click="viewDetail(row.id)">详情</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 订单详情弹窗 -->
    <el-dialog v-model="detailVisible" title="订单详情" width="600px">
      <div v-if="orderDetail" class="order-detail">
        <div class="detail-header">
          <p><b>订单号：</b>{{ orderDetail.order.orderNo }}</p>
          <p><b>状态：</b><el-tag :type="statusType(orderDetail.order.status)">{{ statusLabel(orderDetail.order.status) }}</el-tag></p>
          <p><b>下单时间：</b>{{ orderDetail.order.createTime }}</p>
          <p><b>联系电话：</b>{{ orderDetail.order.phone }}</p>
          <p><b>取药方式：</b>{{ orderDetail.order.address || '到店自取' }}</p>
        </div>
        <el-table :data="orderDetail.items" style="width: 100%; margin-top: 16px">
          <el-table-column prop="drugName" label="药品名称" />
          <el-table-column prop="specification" label="规格" width="120" />
          <el-table-column prop="price" label="单价" width="100">
            <template #default="{ row }"><span class="price-text">¥{{ row.price }}</span></template>
          </el-table-column>
          <el-table-column prop="num" label="数量" width="80" />
          <el-table-column label="小计" width="100">
            <template #default="{ row }"><span class="price-text">¥{{ (row.price * row.num).toFixed(2) }}</span></template>
          </el-table-column>
        </el-table>
        <div class="detail-total">
          <span>合计：</span>
          <span class="total-price">¥{{ orderDetail.order.totalAmount }}</span>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import request from '@/utils/request'

const router = useRouter()
const orders = ref([])
const loading = ref(false)
const detailVisible = ref(false)
const orderDetail = ref(null)

const statusLabel = (s) => {
  const map = { PENDING: '待处理', CONFIRMED: '已确认', COMPLETED: '已完成', CANCELLED: '已取消' }
  return map[s] || s
}

const statusType = (s) => {
  const map = { PENDING: 'warning', CONFIRMED: 'primary', COMPLETED: 'success', CANCELLED: 'info' }
  return map[s] || ''
}

const loadOrders = async () => {
  loading.value = true
  try {
    const res = await request.get('/api/shop/orders')
    orders.value = res.data
  } catch (e) {
    ElMessage.error('获取订单失败')
  } finally {
    loading.value = false
  }
}

const viewDetail = async (id) => {
  try {
    const res = await request.get(`/api/shop/orders/${id}`)
    orderDetail.value = res.data
    detailVisible.value = true
  } catch (e) {
    ElMessage.error('获取订单详情失败')
  }
}

onMounted(() => {
  if (!localStorage.getItem('token')) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }
  loadOrders()
})
</script>

<style scoped>
.orders-card {
  margin-top: 20px;
}

.price-text {
  color: #f56c6c;
  font-weight: bold;
}

.detail-header p {
  margin: 6px 0;
  font-size: 14px;
  color: #606266;
}

.detail-total {
  text-align: right;
  padding: 16px 0;
  font-size: 16px;
}

.total-price {
  font-size: 22px;
  font-weight: bold;
  color: #f56c6c;
}
</style>
