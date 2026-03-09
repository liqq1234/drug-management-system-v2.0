<template>
  <div class="drug-detail" v-loading="loading">
    <el-page-header @back="router.back()" title="返回" />
    <el-card class="detail-card" v-if="drug">
      <el-row :gutter="40">
        <el-col :span="10">
          <div class="drug-img-box">
            <el-icon :size="120" color="#dcdfe6"><FirstAidKit /></el-icon>
          </div>
        </el-col>
        <el-col :span="14">
          <h1 class="drug-title">{{ drug.name }}</h1>
          <el-tag type="success" size="small">{{ drug.typeName }}</el-tag>
          <div class="info-row"><span class="label">编码：</span>{{ drug.code || '暂无' }}</div>
          <div class="info-row"><span class="label">规格：</span>{{ drug.specification || '暂无' }}</div>
          <div class="info-row"><span class="label">单位：</span>{{ drug.unit || '暂无' }}</div>
          <div class="price-row">
            <span class="price">¥{{ drug.price }}</span>
            <el-tag v-if="drug.totalStock > 0" type="success">库存充足 ({{ drug.totalStock }})</el-tag>
            <el-tag v-else type="danger">暂时缺货</el-tag>
          </div>
          <div class="desc" v-if="drug.description">
            <span class="label">药品说明：</span>
            <p>{{ drug.description }}</p>
          </div>
          <div class="action-row">
            <el-input-number v-model="buyNum" :min="1" :max="drug.totalStock || 1" size="large" />
            <el-button type="primary" size="large" :disabled="drug.totalStock <= 0" @click="addToCart">
              <el-icon><ShoppingCart /></el-icon> 加入购物车
            </el-button>
            <el-button type="danger" size="large" :disabled="drug.totalStock <= 0" @click="buyNow">
              立即购买
            </el-button>
          </div>
        </el-col>
      </el-row>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import request from '@/utils/request'

const route = useRoute()
const router = useRouter()
const drug = ref(null)
const loading = ref(false)
const buyNum = ref(1)

const loadDrug = async () => {
  loading.value = true
  try {
    const res = await request.get(`/api/shop/drugs/${route.params.id}`)
    drug.value = res.data
  } catch (e) {
    ElMessage.error('加载药品详情失败')
  } finally {
    loading.value = false
  }
}

const addToCart = () => {
  const cart = JSON.parse(localStorage.getItem('shopCart') || '[]')
  const exist = cart.find(item => item.id === drug.value.id)
  if (exist) {
    exist.num += buyNum.value
  } else {
    cart.push({
      id: drug.value.id,
      name: drug.value.name,
      specification: drug.value.specification,
      unit: drug.value.unit,
      price: drug.value.price,
      num: buyNum.value
    })
  }
  localStorage.setItem('shopCart', JSON.stringify(cart))
  ElMessage.success('已加入购物车')
}

const buyNow = () => {
  addToCart()
  router.push('/shop/cart')
}

onMounted(() => {
  loadDrug()
})
</script>

<style scoped>
.detail-card {
  margin-top: 20px;
}

.drug-img-box {
  height: 300px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f5f7fa;
  border-radius: 12px;
}

.drug-title {
  font-size: 24px;
  color: #303133;
  margin: 0 0 12px;
}

.info-row {
  padding: 8px 0;
  font-size: 14px;
  color: #606266;
}

.label {
  color: #909399;
  font-weight: 500;
}

.price-row {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 16px 0;
  border-top: 1px solid #ebeef5;
  border-bottom: 1px solid #ebeef5;
  margin: 12px 0;
}

.price {
  font-size: 28px;
  font-weight: bold;
  color: #f56c6c;
}

.desc {
  padding: 12px 0;
  font-size: 14px;
  color: #606266;
  line-height: 1.6;
}

.action-row {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-top: 20px;
}
</style>
