<template>
  <div class="inventory-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>实时库存概览</span>
          <div class="header-actions">
            <el-radio-group v-model="locationFilter" size="small" @change="loadData">
              <el-radio-button label="all">全部</el-radio-button>
              <el-radio-button label="1">主库房</el-radio-button>
              <el-radio-button label="2">中心药房</el-radio-button>
            </el-radio-group>
          </div>
        </div>
      </template>

      <el-table :data="tableData" v-loading="loading" style="width: 100%" row-key="id">
        <!-- 基础信息 -->
        <el-table-column type="expand">
          <template #default="props">
            <div class="batch-detail">
              <h4>批次明细</h4>
              <el-descriptions border :column="3">
                <el-descriptions-item label="生产批号">{{ props.row.batchNo }}</el-descriptions-item>
                <el-descriptions-item label="有效期至">
                  <el-tag :type="getExpiryTag(props.row.expiryDate)">{{ props.row.expiryDate }}</el-tag>
                </el-descriptions-item>
                <el-descriptions-item label="进价">￥{{ props.row.purchasePrice }}</el-descriptions-item>
                <el-descriptions-item label="零售价">￥{{ props.row.retailPrice }}</el-descriptions-item>
                <el-descriptions-item label="库位">{{ props.row.locationName }}</el-descriptions-item>
                <el-descriptions-item label="更新时间">{{ props.row.updateTime }}</el-descriptions-item>
              </el-descriptions>
            </div>
          </template>
        </el-table-column>
        
        <el-table-column prop="drugName" label="药品名称" min-width="150" />
        <el-table-column prop="batchNo" label="批号" width="120" />
        <el-table-column prop="locationName" label="库位" width="120">
          <template #default="scope">
            <el-tag effect="plain">{{ scope.row.locationName }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="stockNum" label="库存数量" width="120">
          <template #default="scope">
            <span :class="{'danger-text': scope.row.stockNum < 10}">{{ scope.row.stockNum }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="expiryDate" label="有效期" width="120">
          <template #default="scope">
            <span :class="{'danger-text': isNearExpiry(scope.row.expiryDate)}">{{ scope.row.expiryDate }}</span>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import request from '@/utils/request'
import dayjs from 'dayjs'

const loading = ref(false)
const tableData = ref([])
const locationFilter = ref('all')

const loadData = async () => {
  loading.value = true
  try {
    const params = {}
    if (locationFilter.value !== 'all') {
      params.locationId = locationFilter.value
    }
    const res = await request.get('/api/inventory/list', { params })
    tableData.value = res.data
  } catch (error) {
    ElMessage.error('获取库存列表失败')
  } finally {
    loading.value = false
  }
}

const isNearExpiry = (date) => {
  return dayjs(date).diff(dayjs(), 'day') < 30
}

const getExpiryTag = (date) => {
  const diff = dayjs(date).diff(dayjs(), 'day')
  if (diff < 30) return 'danger'
  if (diff < 90) return 'warning'
  return 'success'
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.batch-detail {
  padding: 20px;
  background-color: #fafafa;
}
.batch-detail h4 {
  margin-top: 0;
  margin-bottom: 15px;
  color: #409eff;
}
.danger-text {
  color: #f56c6c;
  font-weight: bold;
}
</style>
