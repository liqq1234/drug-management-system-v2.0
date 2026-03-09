<template>
  <div class="transfer-container">
    <el-tabs v-model="activeTab" type="border-card">
      <!-- 发起调拨项 -->
      <el-tab-pane label="发起调拨申请" name="apply">
        <el-form :model="transferForm" label-width="100px" style="max-width: 800px">
          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="发货库位">
                <el-select v-model="transferForm.fromLocationId" placeholder="请选择" style="width: 100%">
                  <el-option label="主库房" :value="1" />
                </el-select>
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="接收库位">
                <el-select v-model="transferForm.toLocationId" placeholder="请选择" style="width: 100%">
                  <el-option label="中心药房" :value="2" />
                </el-select>
              </el-form-item>
            </el-col>
          </el-row>

          <el-divider>调拨明细</el-divider>
          
          <el-table :data="transferForm.items" style="width: 100%">
            <el-table-column label="药品/批次" min-width="250">
              <template #default="scope">
                <el-select v-model="scope.row.batchId" filterable placeholder="选择批次" style="width: 100%">
                  <el-option v-for="b in batchOptions" :key="b.id" :label="`${b.drugName} (${b.batchNo}) - 库存:${b.stock}`" :value="b.id" />
                </el-select>
              </template>
            </el-table-column>
            <el-table-column label="调拨数量" width="150">
              <template #default="scope">
                <el-input-number v-model="scope.row.num" :min="1" size="small" />
              </template>
            </el-table-column>
            <el-table-column label="操作" width="80">
              <template #default="scope">
                <el-button type="danger" circle icon="Delete" size="small" @click="removeItem(scope.$index)" />
              </template>
            </el-table-column>
          </el-table>

          <div class="mt-20">
            <el-button @click="addItem">添加药品</el-button>
            <el-button type="primary" :loading="submitting" @click="submitTransfer">立即发出申请</el-button>
          </div>
        </el-form>
      </el-tab-pane>

      <!-- 待接收项 -->
      <el-tab-pane label="待接收调拨" name="receive">
        <el-table :data="pendingOrders" v-loading="loadingOrders" style="width: 100%">
          <el-table-column prop="orderNo" label="单号" width="180" />
          <el-table-column prop="fromLocation" label="来源" />
          <el-table-column prop="toLocation" label="目的" />
          <el-table-column prop="createTime" label="申请时间" width="180" />
          <el-table-column label="操作" width="180">
            <template #default="scope">
              <el-button type="success" size="small" @click="handleConfirm(scope.row.id)">确认接收</el-button>
              <el-button type="danger" size="small" @click="handleReject(scope.row.id)">拒绝</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '@/utils/request'

const activeTab = ref('apply')
const submitting = ref(false)
const loadingOrders = ref(false)

const transferForm = ref({
  fromLocationId: 1,
  toLocationId: 2,
  items: [{ batchId: null, num: 1 }]
})

const pendingOrders = ref([])
const batchOptions = ref([])

const loadBatchOptions = async () => {
  try {
    const res = await request.get('/api/batch/stock-list', { params: { locationId: transferForm.value.fromLocationId } })
    batchOptions.value = res.data.map(item => ({
      id: item.batchId,
      drugName: item.drugName,
      batchNo: item.batchNo,
      stock: item.stockNum
    }))
  } catch (error) {
    ElMessage.error('获取批次列表失败')
  }
}

const loadPendingOrders = async () => {
  loadingOrders.value = true
  try {
    const res = await request.get('/api/transfer/list', { params: { status: 'PENDING' } })
    pendingOrders.value = res.data
  } catch (error) {
    ElMessage.error('获取待接收列表失败')
  } finally {
    loadingOrders.value = false
  }
}

const addItem = () => {
  transferForm.value.items.push({ batchId: null, num: 1 })
}

const removeItem = (index) => {
  transferForm.value.items.splice(index, 1)
}

const submitTransfer = async () => {
  submitting.value = true
  try {
    await request.post('/api/transfer/dispatch', transferForm.value)
    ElMessage.success('申请发出成功')
    transferForm.value.items = [{ batchId: null, num: 1 }]
    loadBatchOptions()
    loadPendingOrders()
  } catch (error) {
    ElMessage.error(error.response?.data?.message || '发出申请失败')
  } finally {
    submitting.value = false
  }
}

const handleConfirm = async (id) => {
  try {
    await request.post(`/api/transfer/confirm/${id}`)
    ElMessage.success('确认收货成功，库存已同步')
    loadPendingOrders()
  } catch (error) {
    ElMessage.error(error.response?.data?.message || '确认收货失败')
  }
}

const handleReject = (id) => {
  ElMessageBox.confirm('确定拒绝该调拨单吗？库存将退回原库房。', '确认', { type: 'warning' }).then(async () => {
    try {
      await request.post(`/api/transfer/reject/${id}`)
      ElMessage.success('已拒绝申请')
      loadPendingOrders()
    } catch (error) {
      ElMessage.error(error.response?.data?.message || '操作失败')
    }
  })
}

watch(activeTab, (val) => {
  if (val === 'receive') loadPendingOrders()
})

onMounted(() => {
  loadBatchOptions()
  loadPendingOrders()
})
</script>

<style scoped>
.mt-20 {
  margin-top: 20px;
}
</style>
