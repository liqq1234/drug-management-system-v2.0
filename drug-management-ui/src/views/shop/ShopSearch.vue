<template>
  <div class="shop-search">
    <div class="search-header">
      <el-input v-model="keyword" placeholder="搜索药品名称..." size="large" clearable @keyup.enter="doSearch">
        <template #append>
          <el-button type="primary" @click="doSearch"><el-icon><Search /></el-icon> 搜索</el-button>
        </template>
      </el-input>
    </div>

    <!-- 分类筛选 -->
    <div class="filter-bar">
      <span class="filter-label">分类：</span>
      <el-tag
        :type="selectedType === null ? 'primary' : 'info'"
        class="filter-tag"
        @click="selectedType = null; doSearch()"
      >全部</el-tag>
      <el-tag
        v-for="t in types"
        :key="t.id"
        :type="selectedType === t.id ? 'primary' : 'info'"
        class="filter-tag"
        @click="selectedType = t.id; doSearch()"
      >{{ t.name }}</el-tag>
    </div>

    <!-- 药品列表 -->
    <el-row :gutter="16" v-loading="loading">
      <el-col :span="6" v-for="drug in drugs" :key="drug.id">
        <el-card shadow="hover" class="drug-card" @click="router.push(`/shop/drug/${drug.id}`)">
          <div class="drug-img">
            <el-icon :size="48" color="#c0c4cc"><FirstAidKit /></el-icon>
          </div>
          <div class="drug-info">
            <h4 class="drug-name">{{ drug.name }}</h4>
            <p class="drug-spec">{{ drug.specification || drug.unit }}</p>
            <div class="drug-bottom">
              <span class="drug-price">¥{{ drug.price }}</span>
              <el-button type="primary" size="small" :disabled="drug.totalStock <= 0" @click.stop="addToCart(drug)">
                加入购物车
              </el-button>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-empty v-if="!loading && drugs.length === 0" description="未找到相关药品" />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import request from '@/utils/request'

const route = useRoute()
const router = useRouter()
const keyword = ref(route.query.keyword || '')
const selectedType = ref(route.query.typeId ? Number(route.query.typeId) : null)
const types = ref([])
const drugs = ref([])
const loading = ref(false)

const loadTypes = async () => {
  try {
    const res = await request.get('/api/shop/types')
    types.value = res.data
  } catch (e) { console.error(e) }
}

const doSearch = async () => {
  loading.value = true
  try {
    const params = {}
    if (keyword.value) params.keyword = keyword.value
    if (selectedType.value) params.typeId = selectedType.value
    const res = await request.get('/api/shop/drugs', { params })
    drugs.value = res.data
  } catch (e) {
    ElMessage.error('搜索失败')
  } finally {
    loading.value = false
  }
}

const addToCart = (drug) => {
  const cart = JSON.parse(localStorage.getItem('shopCart') || '[]')
  const exist = cart.find(item => item.id === drug.id)
  if (exist) {
    exist.num++
  } else {
    cart.push({
      id: drug.id,
      name: drug.name,
      specification: drug.specification,
      unit: drug.unit,
      price: drug.price,
      num: 1
    })
  }
  localStorage.setItem('shopCart', JSON.stringify(cart))
  ElMessage.success(`${drug.name} 已加入购物车`)
}

onMounted(() => {
  loadTypes()
  doSearch()
})
</script>

<style scoped>
.search-header {
  max-width: 600px;
  margin: 0 auto 20px;
}

.filter-bar {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 20px;
  flex-wrap: wrap;
}

.filter-label {
  font-weight: bold;
  color: #606266;
}

.filter-tag {
  cursor: pointer;
}

.drug-card {
  cursor: pointer;
  margin-bottom: 16px;
  transition: transform 0.2s;
}

.drug-card:hover {
  transform: translateY(-4px);
}

.drug-img {
  height: 100px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f5f7fa;
  border-radius: 8px;
  margin-bottom: 12px;
}

.drug-name {
  font-size: 14px;
  color: #303133;
  margin: 0 0 4px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.drug-spec {
  font-size: 12px;
  color: #909399;
  margin: 0 0 8px;
}

.drug-bottom {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.drug-price {
  font-size: 18px;
  font-weight: bold;
  color: #f56c6c;
}
</style>
