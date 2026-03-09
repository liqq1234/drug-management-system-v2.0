<template>
  <div class="cashier-container">
    <el-row :gutter="20">
      <!-- 左侧：收银核心区 -->
      <el-col :span="16">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>收银台 (当前：中心药房)</span>
              <el-input
                v-model="drugSearch"
                placeholder="搜索药品名称/拼音"
                style="width: 300px"
                @keyup.enter="showDrugSearch"
              >
                <template #prefix><el-icon><Search /></el-icon></template>
              </el-input>
            </div>
          </template>

          <el-table :data="cart" style="width: 100%">
            <el-table-column prop="name" label="药品名称" min-width="150" />
            <el-table-column prop="specification" label="规格" width="120" />
            <el-table-column label="单价" width="100">
              <template #default="scope">￥{{ scope.row.price }}</template>
            </el-table-column>
            <el-table-column label="数量" width="180">
              <template #default="scope">
                <el-input-number v-model="scope.row.num" :min="1" size="small" />
              </template>
            </el-table-column>
            <el-table-column label="小计" width="100">
              <template #default="scope">￥{{ (scope.row.price * scope.row.num).toFixed(2) }}</template>
            </el-table-column>
            <el-table-column label="操作" width="80">
              <template #default="scope">
                <el-button type="danger" link icon="Delete" @click="removeFromCart(scope.$index)" />
              </template>
            </el-table-column>
          </el-table>

          <div class="cart-footer">
            <div class="total-info">
              总计：<span class="total-price">￥{{ totalPrice }}</span>
            </div>
            <el-button type="success" size="large" :disabled="cart.length === 0" @click="handleCheckout">
              <el-icon><CreditCard /></el-icon> 确认结算
            </el-button>
          </div>
        </el-card>
      </el-col>

      <!-- 右侧：客户信息 & 支付状态 -->
      <el-col :span="8">
        <el-card header="订单信息">
          <el-form label-position="top">
            <el-form-item label="客户名称/挂号单号">
              <el-input v-model="customerInfo" placeholder="可输入姓名或单号" />
            </el-form-item>
            <el-form-item label="备注">
              <el-input type="textarea" v-model="remark" placeholder="添加备注信息" />
            </el-form-item>
          </el-form>
          
          <el-divider />
          
          <div class="payment-methods">
            <el-button type="primary" plain>微信支付</el-button>
            <el-button type="success" plain>支付宝</el-button>
            <el-button type="info" plain>现金</el-button>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 模拟搜索药品的弹窗 -->
    <el-dialog v-model="searchVisible" title="选择药品" width="600px">
      <el-table :data="searchResults" @row-click="addToCart">
        <el-table-column prop="name" label="药品名称" />
        <el-table-column prop="specification" label="规格" />
        <el-table-column prop="price" label="零售价" />
        <el-table-column prop="stock" label="药房现有库存" />
      </el-table>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { ElMessage } from 'element-plus'
import request from '@/utils/request'

const drugSearch = ref('')
const customerInfo = ref('')
const remark = ref('')
const cart = ref([])
const searchVisible = ref(false)
const searchResults = ref([])
const searchLoading = ref(false)

const totalPrice = computed(() => {
  return cart.value.reduce((sum, item) => sum + (item.price * item.num), 0).toFixed(2)
})

const showDrugSearch = async () => {
  searchVisible.value = true
  if (!drugSearch.value.trim()) return
  searchLoading.value = true
  try {
    const res = await request.get('/api/inventory/search', {
      params: { locationId: 2, keyword: drugSearch.value }
    })
    searchResults.value = res.data.map(item => ({
      id: item.drugId,
      name: item.drugName,
      specification: item.batchNo,
      price: item.retailPrice,
      stock: item.stockNum
    }))
  } catch (error) {
    ElMessage.error('搜索药品失败')
  } finally {
    searchLoading.value = false
  }
}

const addToCart = (row) => {
  const exist = cart.value.find(item => item.id === row.id)
  if (exist) {
    exist.num++
  } else {
    cart.value.push({ ...row, num: 1 })
  }
  searchVisible.value = false
  drugSearch.value = ''
  ElMessage.success(`${row.name} 已加入购物车`)
}

const removeFromCart = (index) => {
  cart.value.splice(index, 1)
}

const handleCheckout = async () => {
  const orderData = {
    customerInfo: customerInfo.value,
    locationId: 2,
    items: cart.value.map(item => ({
      drugId: item.id,
      num: item.num
    }))
  }

  try {
    const res = await request.post('/api/sales/submit', orderData)
    ElMessage({
      message: `结算成功！订单号：${res.data.orderNo}，利润已自动核算并记录。`,
      type: 'success',
      duration: 5000
    })
    cart.value = []
    customerInfo.value = ''
  } catch (error) {
    ElMessage.error('结算失败，原因：' + (error.response?.data?.message || '未知错误'))
  }
}
</script>

<style scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.cart-footer {
  margin-top: 30px;
  display: flex;
  justify-content: flex-end;
  align-items: center;
  gap: 30px;
}
.total-info {
  font-size: 20px;
}
.total-price {
  color: #f56c6c;
  font-size: 32px;
  font-weight: bold;
}
.payment-methods {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 10px;
}
</style>
