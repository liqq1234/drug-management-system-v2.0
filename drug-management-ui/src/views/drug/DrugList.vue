<template>
  <div class="drug-list-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>药品档案管理</span>
          <el-button type="primary" @click="handleAdd">
            <el-icon><Plus /></el-icon>新增药品
          </el-button>
        </div>
      </template>

      <!-- 搜索栏 -->
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="药品名称">
          <el-input v-model="searchForm.name" placeholder="请输入药品名称" clearable />
        </el-form-item>
        <el-form-item label="代码">
          <el-input v-model="searchForm.code" placeholder="请输入药品代码" clearable />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="resetSearch">重置</el-button>
        </el-form-item>
      </el-form>

      <!-- 表格 -->
      <el-table :data="tableData" v-loading="loading" style="width: 100%">
        <el-table-column prop="code" label="药品编码" width="120" />
        <el-table-column prop="name" label="名称" min-width="150" />
        <el-table-column prop="specification" label="规格" width="120" />
        <el-table-column prop="unit" label="单位" width="80" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="scope">
            <el-tag :type="scope.row.status === 1 ? 'success' : 'info'">
              {{ scope.row.status === 1 ? '正常' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180" />
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="scope">
            <el-button size="small" @click="handleEdit(scope.row)">编辑</el-button>
            <el-button size="small" type="danger" @click="handleDelete(scope.row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 编辑/新增对话框 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="500px">
      <el-form :model="drugForm" label-width="80px">
        <el-form-item label="名称">
          <el-input v-model="drugForm.name" />
        </el-form-item>
        <el-form-item label="代码">
          <el-input v-model="drugForm.code" />
        </el-form-item>
        <el-form-item label="规格">
          <el-input v-model="drugForm.specification" />
        </el-form-item>
        <el-form-item label="单位">
          <el-select v-model="drugForm.unit" placeholder="请选择">
            <el-option label="盒" value="盒" />
            <el-option label="瓶" value="瓶" />
            <el-option label="支" value="支" />
            <el-option label="袋" value="袋" />
          </el-select>
        </el-form-item>
        <el-form-item label="描述">
          <el-input type="textarea" v-model="drugForm.description" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitForm">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '@/utils/request'

const loading = ref(false)
const tableData = ref([])
const searchForm = ref({ name: '', code: '' })
const dialogVisible = ref(false)
const dialogTitle = ref('新增药品')
const drugForm = ref({
  id: null,
  name: '',
  code: '',
  specification: '',
  unit: '',
  description: '',
  status: 1
})

const loadData = async () => {
  loading.value = true
  try {
    const res = await request.get('/api/drug/list')
    tableData.value = res.data
  } catch (error) {
    ElMessage.error('获取列表失败')
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  // 简化的前端过滤实现
  loadData()
}

const resetSearch = () => {
  searchForm.value = { name: '', code: '' }
  loadData()
}

const handleAdd = () => {
  dialogTitle.value = '新增药品'
  drugForm.value = { id: null, name: '', code: '', specification: '', unit: '', description: '', status: 1 }
  dialogVisible.value = true
}

const handleEdit = (row) => {
  dialogTitle.value = '编辑药品'
  drugForm.value = { ...row }
  dialogVisible.value = true
}

const submitForm = async () => {
  try {
    await request.post('/api/drug/save', drugForm.value)
    ElMessage.success('保存成功')
    dialogVisible.value = false
    loadData()
  } catch (error) {
    ElMessage.error('保存失败')
  }
}

const handleDelete = (row) => {
  ElMessageBox.confirm('确定要删除该药品档案吗？此操作不可逆。', '提示', {
    type: 'warning'
  }).then(async () => {
    try {
      await request.delete(`/api/drug/${row.id}`)
      ElMessage.success('删除成功')
      loadData()
    } catch (error) {
      ElMessage.error('删除失败')
    }
  })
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
.search-form {
  margin-bottom: 20px;
}
</style>
