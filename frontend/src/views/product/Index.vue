<template>
  <div class="product-page">
    <div class="page-title">商品管理</div>
    
    <div class="search-form">
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="关键词">
          <el-input v-model="searchForm.keyword" placeholder="商品名称/编码" clearable style="width: 180px" />
        </el-form-item>
        <el-form-item label="分类">
          <el-tree-select v-model="searchForm.categoryId" :data="categoryTree" :props="{ label: 'name', children: 'children', value: 'id' }" check-strictly clearable placeholder="全部" style="width: 160px" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="全部" clearable style="width: 100px">
            <el-option label="启用" :value="1" /><el-option label="停用" :value="0" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :icon="Search" @click="handleSearch">搜索</el-button>
          <el-button :icon="Refresh" @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </div>
    
    <el-card shadow="hover">
      <template #header>
        <div class="card-header">
          <span class="title">商品列表</span>
          <el-button type="primary" :icon="Plus" @click="handleAdd">新增商品</el-button>
        </div>
      </template>
      
      <el-table :data="tableData" v-loading="loading" style="width: 100%">
        <el-table-column prop="code" label="商品编码" width="120" />
        <el-table-column prop="name" label="商品名称" min-width="150" />
        <el-table-column prop="categoryName" label="分类" width="120" />
        <el-table-column prop="spec" label="规格型号" width="150" show-overflow-tooltip />
        <el-table-column prop="unit" label="单位" width="80" align="center" />
        <el-table-column prop="price" label="参考价" width="100" align="right">
          <template #default="{ row }">¥{{ row.price?.toFixed(2) }}</template>
        </el-table-column>
        <el-table-column prop="warningStock" label="预警库存" width="90" align="center" />
        <el-table-column prop="status" label="状态" width="80" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small">{{ row.status === 1 ? '启用' : '停用' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="handleEdit(row)">编辑</el-button>
            <el-button :type="row.status === 1 ? 'warning' : 'success'" link size="small" @click="handleToggleStatus(row)">{{ row.status === 1 ? '停用' : '启用' }}</el-button>
            <el-button type="danger" link size="small" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <el-pagination v-model:current-page="pagination.pageNum" v-model:page-size="pagination.pageSize" :total="pagination.total" :page-sizes="[10, 20, 50]" layout="total, sizes, prev, pager, next, jumper" background style="margin-top: 20px; justify-content: flex-end" @change="fetchData" />
    </el-card>
    
    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑商品' : '新增商品'" width="650px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="商品编码" prop="code"><el-input v-model="form.code" placeholder="请输入商品编码" /></el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="商品名称" prop="name"><el-input v-model="form.name" placeholder="请输入商品名称" /></el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="分类" prop="categoryId">
              <el-tree-select v-model="form.categoryId" :data="categoryTree" :props="{ label: 'name', children: 'children', value: 'id' }" check-strictly clearable placeholder="请选择分类" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="单位" prop="unit"><el-input v-model="form.unit" placeholder="如：个、箱、件" /></el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="规格型号" prop="spec"><el-input v-model="form.spec" placeholder="请输入规格型号" /></el-form-item>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="参考价格" prop="price"><el-input-number v-model="form.price" :min="0" :precision="2" style="width: 100%" /></el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="预警库存" prop="warningStock"><el-input-number v-model="form.warningStock" :min="0" style="width: 100%" /></el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="状态" prop="status">
          <el-select v-model="form.status" style="width: 100%"><el-option label="启用" :value="1" /><el-option label="停用" :value="0" /></el-select>
        </el-form-item>
        <el-form-item label="备注" prop="remark"><el-input v-model="form.remark" type="textarea" :rows="2" placeholder="请输入备注" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh, Plus } from '@element-plus/icons-vue'
import api from '@/api'

const loading = ref(false)
const submitLoading = ref(false)
const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref(null)
const tableData = ref([])
const categoryTree = ref([])
const searchForm = reactive({ keyword: '', categoryId: null, status: null })
const pagination = reactive({ pageNum: 1, pageSize: 10, total: 0 })
const form = reactive({ id: null, code: '', name: '', categoryId: null, unit: '', spec: '', price: 0, warningStock: 10, status: 1, remark: '' })
const rules = { code: [{ required: true, message: '请输入商品编码', trigger: 'blur' }], name: [{ required: true, message: '请输入商品名称', trigger: 'blur' }] }

const fetchCategories = async () => { const res = await api.category.tree(); if (res.code === 200) categoryTree.value = res.data }
const fetchData = async () => {
  loading.value = true
  try {
    const res = await api.product.page({ pageNum: pagination.pageNum, pageSize: pagination.pageSize, ...searchForm })
    if (res.code === 200) { tableData.value = res.data.records; pagination.total = res.data.total }
  } finally { loading.value = false }
}
const handleSearch = () => { pagination.pageNum = 1; fetchData() }
const handleReset = () => { Object.assign(searchForm, { keyword: '', categoryId: null, status: null }); handleSearch() }
const handleAdd = () => { isEdit.value = false; Object.assign(form, { id: null, code: '', name: '', categoryId: null, unit: '', spec: '', price: 0, warningStock: 10, status: 1, remark: '' }); dialogVisible.value = true }
const handleEdit = (row) => { isEdit.value = true; Object.assign(form, row); dialogVisible.value = true }
const handleSubmit = async () => {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (valid) {
      submitLoading.value = true
      try { const res = await api.product.save(form); if (res.code === 200) { ElMessage.success(isEdit.value ? '更新成功' : '新增成功'); dialogVisible.value = false; fetchData() } else ElMessage.error(res.message) }
      finally { submitLoading.value = false }
    }
  })
}
const handleToggleStatus = async (row) => { const res = await api.product.updateStatus(row.id, { status: row.status === 1 ? 0 : 1 }); if (res.code === 200) { ElMessage.success('状态更新成功'); fetchData() } }
const handleDelete = (row) => { ElMessageBox.confirm('确定要删除该商品吗？', '提示', { type: 'warning' }).then(async () => { const res = await api.product.delete(row.id); if (res.code === 200) { ElMessage.success('删除成功'); fetchData() } }).catch(() => {}) }

onMounted(() => { fetchCategories(); fetchData() })
</script>

<style lang="scss" scoped>.product-page { .card-header { display: flex; justify-content: space-between; align-items: center; } }</style>
