<template>
  <div class="shop-home">
    <!-- 搜索栏 -->
    <div class="search-section">
      <h1 class="welcome-title">欢迎来到智慧药店</h1>
      <p class="welcome-sub">专业药品，安心购药</p>
      <div class="search-bar">
        <el-input
          v-model="searchKeyword"
          placeholder="搜索药品名称..."
          size="large"
          @keyup.enter="goSearch"
          clearable
        >
          <template #append>
            <el-button type="primary" @click="goSearch">
              <el-icon><Search /></el-icon> 搜索
            </el-button>
          </template>
        </el-input>
      </div>
    </div>

    <!-- 药品分类 -->
    <div class="section">
      <h2 class="section-title">药品分类</h2>
      <el-row :gutter="16">
        <el-col :span="6" v-for="type in types" :key="type.id">
          <el-card shadow="hover" class="type-card" @click="goType(type.id)">
            <div class="type-content">
              <el-icon :size="32" color="#409eff"><Coin /></el-icon>
              <span>{{ type.name }}</span>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </div>

    <!-- 推荐药品 -->
    <div class="section">
      <h2 class="section-title">热门药品</h2>
      <el-row :gutter="16">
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
                <el-tag v-if="drug.totalStock > 0" type="success" size="small">有货</el-tag>
                <el-tag v-else type="info" size="small">缺货</el-tag>
              </div>
            </div>
          </el-card>
        </el-col>
      </el-row>
      <div v-if="drugs.length === 0" class="empty-tip">
        <el-empty description="暂无药品数据" />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import request from '@/utils/request'

const router = useRouter()
const searchKeyword = ref('')
const types = ref([])
const drugs = ref([])

const loadTypes = async () => {
  try {
    const res = await request.get('/api/shop/types')
    types.value = res.data
  } catch (e) { console.error(e) }
}

const loadDrugs = async () => {
  try {
    const res = await request.get('/api/shop/drugs')
    drugs.value = res.data.slice(0, 8)
  } catch (e) { console.error(e) }
}

const goSearch = () => {
  router.push({ path: '/shop/search', query: { keyword: searchKeyword.value } })
}

const goType = (typeId) => {
  router.push({ path: '/shop/search', query: { typeId } })
}

onMounted(() => {
  loadTypes()
  loadDrugs()
})
</script>

<style scoped>
.search-section {
  text-align: center;
  padding: 60px 0 50px;
  background-color: #ffffff;
  background-image: radial-gradient(#e5e7eb 1px, transparent 1px);
  background-size: 20px 20px;
  border: 1px solid #f3f4f6;
  border-radius: 16px;
  margin-bottom: 35px;
  color: #1f2937;
  box-shadow: 0 10px 15px -3px rgba(0, 0, 0, 0.05);
  position: relative;
  overflow: hidden;
}

.search-section::after {
  content: "";
  position: absolute;
  bottom: 0;
  left: 50%;
  transform: translateX(-50%);
  width: 60px;
  height: 4px;
  background: #409eff;
  border-radius: 2px 2px 0 0;
}

.welcome-title {
  font-size: 28px;
  margin-bottom: 8px;
}

.welcome-sub {
  font-size: 14px;
  opacity: 0.85;
  margin-bottom: 20px;
}

.search-bar {
  max-width: 500px;
  margin: 0 auto;
}

.section {
  margin-bottom: 30px;
}

.section-title {
  font-size: 20px;
  color: #303133;
  margin-bottom: 16px;
  padding-left: 12px;
  border-left: 4px solid #409eff;
}

.type-card {
  cursor: pointer;
  margin-bottom: 12px;
  transition: transform 0.2s;
}

.type-card:hover {
  transform: translateY(-3px);
}

.type-content {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 8px 0;
  font-size: 15px;
  font-weight: 500;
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

.drug-info {
  padding: 0 4px;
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

.empty-tip {
  text-align: center;
  padding: 40px;
}
</style>
