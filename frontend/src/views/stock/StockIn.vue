<template>
  <div class="stock-in-page">
    <div class="page-title">入库管理</div>
    
    <div class="search-form">
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="仓库"><el-select v-model="searchForm.warehouseId" placeholder="全部" clearable style="width: 150px"><el-option v-for="w in warehouses" :key="w.id" :label="w.name" :value="w.id" /></el-select></el-form-item>
        <el-form-item label="类型"><el-select v-model="searchForm.type" placeholder="全部" clearable style="width: 120px"><el-option label="采购入库" :value="1" /><el-option label="退货入库" :value="2" /><el-option label="调拨入库" :value="3" /></el-select></el-form-item>
        <el-form-item label="状态"><el-select v-model="searchForm.status" placeholder="全部" clearable style="width: 120px"><el-option label="待审核" :value="0" /><el-option label="已完成" :value="1" /><el-option label="已取消" :value="2" /></el-select></el-form-item>
        <el-form-item><el-button type="primary" :icon="Search" @click="handleSearch">搜索</el-button><el-button :icon="Refresh" @click="handleReset">重置</el-button></el-form-item>
      </el-form>
    </div>
    
    <el-card shadow="hover">
      <template #header><div class="card-header"><span class="title">入库单列表</span><el-button type="primary" :icon="Plus" @click="handleAdd">新增入库单</el-button></div></template>
      
      <el-table :data="tableData" v-loading="loading" style="width: 100%">
        <el-table-column prop="orderNo" label="单号" width="160" />
        <el-table-column prop="warehouseName" label="仓库" width="150" />
        <el-table-column prop="type" label="类型" width="100"><template #default="{ row }"><el-tag size="small">{{ typeMap[row.type] }}</el-tag></template></el-table-column>
        <el-table-column prop="supplier" label="供应商" min-width="150" />
        <el-table-column prop="operatorName" label="操作员" width="100" />
        <el-table-column prop="status" label="状态" width="100"><template #default="{ row }"><el-tag :type="statusTypeMap[row.status]" size="small">{{ statusMap[row.status] }}</el-tag></template></el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="170" />
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="handleView(row)">详情</el-button>
            <el-button v-if="row.status === 0" type="success" link size="small" @click="handleApprove(row)">审核</el-button>
            <el-button v-if="row.status === 0" type="warning" link size="small" @click="handleCancel(row)">取消</el-button>
            <el-button v-if="row.status !== 1" type="danger" link size="small" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-pagination v-model:current-page="pagination.pageNum" v-model:page-size="pagination.pageSize" :total="pagination.total" :page-sizes="[10, 20, 50]" layout="total, sizes, prev, pager, next, jumper" background style="margin-top: 20px; justify-content: flex-end" @change="fetchData" />
    </el-card>
    
    <el-dialog v-model="dialogVisible" :title="isView ? '入库单详情' : '新增入库单'" width="800px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px" :disabled="isView">
        <el-row :gutter="20">
          <el-col :span="12"><el-form-item label="仓库" prop="warehouseId"><el-select v-model="form.warehouseId" placeholder="请选择仓库" style="width: 100%"><el-option v-for="w in warehouses" :key="w.id" :label="w.name" :value="w.id" /></el-select></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="入库类型" prop="type"><el-select v-model="form.type" placeholder="请选择类型" style="width: 100%"><el-option label="采购入库" :value="1" /><el-option label="退货入库" :value="2" /><el-option label="调拨入库" :value="3" /></el-select></el-form-item></el-col>
        </el-row>
        <el-form-item label="供应商" prop="supplier"><el-input v-model="form.supplier" placeholder="请输入供应商" /></el-form-item>
        <el-form-item label="备注"><el-input v-model="form.remark" type="textarea" :rows="2" /></el-form-item>
        
        <el-divider content-position="left">入库商品明细</el-divider>
        <el-button v-if="!isView" type="primary" :icon="Plus" size="small" @click="addItem" style="margin-bottom: 12px">添加商品</el-button>
        <el-table :data="form.items" border size="small">
          <el-table-column prop="productId" label="商品" min-width="200">
            <template #default="{ row }">
              <el-select v-if="!isView" v-model="row.productId" placeholder="选择商品" filterable style="width: 100%"><el-option v-for="p in products" :key="p.id" :label="`${p.code} - ${p.name}`" :value="p.id" /></el-select>
              <span v-else>{{ row.productName }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="quantity" label="数量" width="150"><template #default="{ row }"><el-input-number v-if="!isView" v-model="row.quantity" :min="1" size="small" controls-position="right" style="width: 100%" /><span v-else>{{ row.quantity }}</span></template></el-table-column>
          <el-table-column prop="price" label="单价" width="150"><template #default="{ row }"><el-input-number v-if="!isView" v-model="row.price" :min="0" :precision="2" size="small" controls-position="right" style="width: 100%" /><span v-else>¥{{ row.price?.toFixed(2) }}</span></template></el-table-column>
          <el-table-column v-if="!isView" label="操作" width="80"><template #default="{ $index }"><el-button type="danger" link size="small" @click="removeItem($index)">删除</el-button></template></el-table-column>
        </el-table>
      </el-form>
      <template #footer v-if="!isView"><el-button @click="dialogVisible = false">取消</el-button><el-button type="primary" :loading="submitLoading" @click="handleSubmit">确定</el-button></template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh, Plus } from '@element-plus/icons-vue'
import api from '@/api'

const loading = ref(false); const submitLoading = ref(false); const dialogVisible = ref(false); const isView = ref(false); const formRef = ref(null)
const tableData = ref([]); const warehouses = ref([]); const products = ref([])
const searchForm = reactive({ warehouseId: null, type: null, status: null })
const pagination = reactive({ pageNum: 1, pageSize: 10, total: 0 })
const form = reactive({ id: null, warehouseId: null, type: 1, supplier: '', remark: '', items: [] })
const rules = { warehouseId: [{ required: true, message: '请选择仓库', trigger: 'change' }], type: [{ required: true, message: '请选择类型', trigger: 'change' }] }
const typeMap = { 1: '采购入库', 2: '退货入库', 3: '调拨入库' }
const statusMap = { 0: '待审核', 1: '已完成', 2: '已取消' }
const statusTypeMap = { 0: 'warning', 1: 'success', 2: 'info' }

const fetchBaseData = async () => { const [w, p] = await Promise.all([api.warehouse.list({ status: 1 }), api.product.list({ status: 1 })]); warehouses.value = w.data || []; products.value = p.data || [] }
const fetchData = async () => { loading.value = true; try { const res = await api.stockIn.page({ pageNum: pagination.pageNum, pageSize: pagination.pageSize, ...searchForm }); if (res.code === 200) { tableData.value = res.data.records; pagination.total = res.data.total } } finally { loading.value = false } }
const handleSearch = () => { pagination.pageNum = 1; fetchData() }
const handleReset = () => { Object.assign(searchForm, { warehouseId: null, type: null, status: null }); handleSearch() }
const handleAdd = () => { isView.value = false; Object.assign(form, { id: null, warehouseId: null, type: 1, supplier: '', remark: '', items: [] }); dialogVisible.value = true }
const handleView = async (row) => { isView.value = true; const res = await api.stockIn.getById(row.id); if (res.code === 200) { Object.assign(form, res.data); dialogVisible.value = true } }
const addItem = () => { form.items.push({ productId: null, quantity: 1, price: 0 }) }
const removeItem = (index) => { form.items.splice(index, 1) }
const handleSubmit = async () => {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (valid) {
      if (form.items.length === 0) { ElMessage.warning('请添加入库商品'); return }
      submitLoading.value = true
      try { const res = await api.stockIn.save(form); if (res.code === 200) { ElMessage.success('保存成功'); dialogVisible.value = false; fetchData() } else ElMessage.error(res.message) }
      finally { submitLoading.value = false }
    }
  })
}
const handleApprove = (row) => { ElMessageBox.confirm('确定要审核通过该入库单吗？审核后将增加库存。', '提示', { type: 'warning' }).then(async () => { const res = await api.stockIn.approve(row.id); if (res.code === 200) { ElMessage.success('审核完成'); fetchData() } else ElMessage.error(res.message) }).catch(() => {}) }
const handleCancel = (row) => { ElMessageBox.confirm('确定要取消该入库单吗？', '提示', { type: 'warning' }).then(async () => { const res = await api.stockIn.cancel(row.id); if (res.code === 200) { ElMessage.success('取消成功'); fetchData() } }).catch(() => {}) }
const handleDelete = (row) => { ElMessageBox.confirm('确定要删除该入库单吗？', '提示', { type: 'warning' }).then(async () => { const res = await api.stockIn.delete(row.id); if (res.code === 200) { ElMessage.success('删除成功'); fetchData() } }).catch(() => {}) }

onMounted(() => { fetchBaseData(); fetchData() })
</script>

<style lang="scss" scoped>.stock-in-page { .card-header { display: flex; justify-content: space-between; align-items: center; } }</style>
