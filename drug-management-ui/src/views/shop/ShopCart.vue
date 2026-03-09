<template>
  <div class="shop-cart">
    <el-page-header @back="router.back()" title="返回" content="购物车" />

    <el-card class="cart-card" v-if="cart.length > 0">
      <el-table :data="cart" style="width: 100%">
        <el-table-column label="药品名称" prop="name" min-width="180" />
        <el-table-column label="规格" prop="specification" width="140" />
        <el-table-column label="单价" width="100">
          <template #default="{ row }">
            <span class="price-text">¥{{ row.price }}</span>
          </template>
        </el-table-column>
        <el-table-column label="数量" width="160">
          <template #default="{ row, $index }">
            <el-input-number v-model="row.num" :min="1" :max="99" size="small" @change="saveCart" />
          </template>
        </el-table-column>
        <el-table-column label="小计" width="120">
          <template #default="{ row }">
            <span class="price-text">¥{{ (row.price * row.num).toFixed(2) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="80">
          <template #default="{ $index }">
            <el-button type="danger" size="small" text @click="removeItem($index)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="cart-footer">
        <div class="cart-summary">
          <span>共 <b>{{ totalCount }}</b> 件商品，合计：</span>
          <span class="total-price">¥{{ totalPrice }}</span>
        </div>
        <div class="cart-actions">
          <el-button @click="clearCart">清空购物车</el-button>
          <el-button type="primary" size="large" @click="goCheckout">去结算</el-button>
        </div>
      </div>
    </el-card>

    <el-empty v-else description="购物车是空的">
      <el-button type="primary" @click="router.push('/shop/search')">去选药</el-button>
    </el-empty>

    <!-- 结算弹窗 -->
    <el-dialog v-model="checkoutVisible" title="确认订单" width="500px">
      <el-form label-width="80px">
        <el-form-item label="联系电话">
          <el-input v-model="orderForm.phone" placeholder="请输入手机号" />
        </el-form-item>
        <el-form-item label="取药方式">
          <el-input v-model="orderForm.address" placeholder="到店自取 / 填写收货地址" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="orderForm.remark" type="textarea" placeholder="如有特殊需求请备注" />
        </el-form-item>
      </el-form>
      <div class="checkout-summary">
        <span>应付金额：</span>
        <span class="total-price">¥{{ totalPrice }}</span>
      </div>
      <template #footer>
        <el-button @click="checkoutVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submitOrder">提交订单</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import request from '@/utils/request'

const router = useRouter()
const cart = ref([])
const checkoutVisible = ref(false)
const submitting = ref(false)
const orderForm = ref({ phone: '', address: '', remark: '' })

const loadCart = () => {
  cart.value = JSON.parse(localStorage.getItem('shopCart') || '[]')
}

const saveCart = () => {
  localStorage.setItem('shopCart', JSON.stringify(cart.value))
}

const removeItem = (index) => {
  cart.value.splice(index, 1)
  saveCart()
}

const clearCart = () => {
  cart.value = []
  saveCart()
}

const totalCount = computed(() => cart.value.reduce((sum, item) => sum + item.num, 0))
const totalPrice = computed(() => cart.value.reduce((sum, item) => sum + item.price * item.num, 0).toFixed(2))

const goCheckout = () => {
  if (!localStorage.getItem('token')) {
    ElMessage.warning('请先登录后再下单')
    router.push('/login')
    return
  }
  checkoutVisible.value = true
}

const submitOrder = async () => {
  if (!orderForm.value.phone) {
    ElMessage.warning('请填写联系电话')
    return
  }
  submitting.value = true
  try {
    const res = await request.post('/api/shop/order', {
      phone: orderForm.value.phone,
      address: orderForm.value.address,
      remark: orderForm.value.remark,
      items: cart.value.map(item => ({ drugId: item.id, num: item.num }))
    })
    ElMessage.success(`下单成功！订单号：${res.data.orderNo}`)
    clearCart()
    checkoutVisible.value = false
    router.push('/shop/orders')
  } catch (error) {
    ElMessage.error(error.response?.data?.message || '下单失败')
  } finally {
    submitting.value = false
  }
}

onMounted(() => {
  loadCart()
})
</script>

<style scoped>
.cart-card {
  margin-top: 20px;
}

.price-text {
  color: #f56c6c;
  font-weight: bold;
}

.cart-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 20px;
  padding-top: 20px;
  border-top: 1px solid #ebeef5;
}

.total-price {
  font-size: 24px;
  font-weight: bold;
  color: #f56c6c;
}

.cart-actions {
  display: flex;
  gap: 12px;
}

.checkout-summary {
  text-align: right;
  padding: 16px 0;
  font-size: 16px;
}
</style>
