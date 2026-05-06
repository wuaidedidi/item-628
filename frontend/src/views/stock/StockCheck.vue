<template>
  <div class="stock-check-page">
    <div class="page-title">库存盘点</div>
    <div class="search-form">
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="仓库"><el-select v-model="searchForm.warehouseId" placeholder="全部" clearable style="width: 150px"><el-option v-for="w in warehouses" :key="w.id" :label="w.name" :value="w.id" /></el-select></el-form-item>
        <el-form-item label="状态"><el-select v-model="searchForm.status" placeholder="全部" clearable style="width: 120px"><el-option label="盘点中" :value="0" /><el-option label="已完成" :value="1" /><el-option label="已取消" :value="2" /></el-select></el-form-item>
        <el-form-item><el-button type="primary" @click="handleSearch">搜索</el-button><el-button @click="handleReset">重置</el-button></el-form-item>
      </el-form>
    </div>
    <el-card shadow="hover">
      <template #header><div class="card-header"><span class="title">盘点单列表</span><el-button type="primary" @click="handleAdd">新增盘点</el-button></div></template>
      <el-table :data="tableData" v-loading="loading">
        <el-table-column prop="checkNo" label="盘点单号" width="160" />
        <el-table-column prop="warehouseName" label="仓库" width="150" />
        <el-table-column prop="operatorName" label="操作员" width="100" />
        <el-table-column prop="status" label="状态" width="100"><template #default="{ row }"><el-tag :type="row.status === 1 ? 'success' : row.status === 0 ? 'warning' : 'info'" size="small">{{ ['盘点中','已完成','已取消'][row.status] }}</el-tag></template></el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="170" />
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="handleView(row)">详情</el-button>
            <el-button v-if="row.status === 0" type="success" link size="small" @click="handleComplete(row)">完成</el-button>
            <el-button v-if="row.status !== 1" type="danger" link size="small" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-pagination v-model:current-page="pagination.pageNum" v-model:page-size="pagination.pageSize" :total="pagination.total" layout="total, prev, pager, next" background style="margin-top: 20px" @change="fetchData" />
    </el-card>
    <el-dialog v-model="dialogVisible" :title="isView ? '盘点详情' : '新增盘点'" width="700px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px" :disabled="isView">
        <el-form-item label="仓库" prop="warehouseId"><el-select v-model="form.warehouseId" placeholder="请选择" style="width: 100%"><el-option v-for="w in warehouses" :key="w.id" :label="w.name" :value="w.id" /></el-select></el-form-item>
        <el-divider>盘点商品</el-divider>
        <el-button v-if="!isView" type="primary" size="small" @click="form.items.push({ productId: null, systemQuantity: 0, actualQuantity: 0 })">添加商品</el-button>
        <el-table :data="form.items" border size="small" style="margin-top: 12px">
          <el-table-column label="商品" min-width="180"><template #default="{ row }"><el-select v-if="!isView" v-model="row.productId" filterable @change="(v) => { const p = products.find(x => x.id === v); row.systemQuantity = 0 }"><el-option v-for="p in products" :key="p.id" :label="p.name" :value="p.id" /></el-select><span v-else>{{ row.productName }}</span></template></el-table-column>
          <el-table-column prop="systemQuantity" label="系统数量" width="100" align="center" />
          <el-table-column prop="actualQuantity" label="实际数量" width="150"><template #default="{ row }"><el-input-number v-if="!isView" v-model="row.actualQuantity" :min="0" size="small" controls-position="right" style="width: 100%" /><span v-else>{{ row.actualQuantity }}</span></template></el-table-column>
          <el-table-column label="差异" width="80" align="center"><template #default="{ row }"><span :class="{ 'text-danger': row.actualQuantity - row.systemQuantity !== 0 }">{{ row.actualQuantity - row.systemQuantity }}</span></template></el-table-column>
          <el-table-column v-if="!isView" label="操作" width="60"><template #default="{ $index }"><el-button type="danger" link size="small" @click="form.items.splice($index, 1)">删除</el-button></template></el-table-column>
        </el-table>
      </el-form>
      <template #footer v-if="!isView"><el-button @click="dialogVisible = false">取消</el-button><el-button type="primary" :loading="submitLoading" @click="handleSubmit">确定</el-button></template>
    </el-dialog>
  </div>
</template>
<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import api from '@/api'
const loading = ref(false), submitLoading = ref(false), dialogVisible = ref(false), isView = ref(false), formRef = ref(null)
const tableData = ref([]), warehouses = ref([]), products = ref([])
const searchForm = reactive({ warehouseId: null, status: null })
const pagination = reactive({ pageNum: 1, pageSize: 10, total: 0 })
const form = reactive({ id: null, warehouseId: null, remark: '', items: [] })
const rules = { warehouseId: [{ required: true, message: '请选择仓库', trigger: 'change' }] }
const fetchBaseData = async () => { const [w, p] = await Promise.all([api.warehouse.list({ status: 1 }), api.product.list({ status: 1 })]); warehouses.value = w.data || []; products.value = p.data || [] }
const fetchData = async () => { loading.value = true; try { const res = await api.stockCheck.page({ pageNum: pagination.pageNum, pageSize: pagination.pageSize, ...searchForm }); if (res.code === 200) { tableData.value = res.data.records; pagination.total = res.data.total } } finally { loading.value = false } }
const handleSearch = () => { pagination.pageNum = 1; fetchData() }
const handleReset = () => { Object.assign(searchForm, { warehouseId: null, status: null }); handleSearch() }
const handleAdd = () => { isView.value = false; Object.assign(form, { id: null, warehouseId: null, remark: '', items: [] }); dialogVisible.value = true }
const handleView = async (row) => { isView.value = true; const res = await api.stockCheck.getById(row.id); if (res.code === 200) { Object.assign(form, res.data); dialogVisible.value = true } }
const handleSubmit = async () => { if (!formRef.value) return; await formRef.value.validate(async (valid) => { if (valid) { if (!form.items.length) { ElMessage.warning('请添加商品'); return }; submitLoading.value = true; try { const res = await api.stockCheck.save(form); if (res.code === 200) { ElMessage.success('保存成功'); dialogVisible.value = false; fetchData() } else ElMessage.error(res.message) } finally { submitLoading.value = false } } }) }
const handleComplete = (row) => { ElMessageBox.confirm('完成盘点将更新库存，确定继续？', '提示').then(async () => { const res = await api.stockCheck.complete(row.id); if (res.code === 200) { ElMessage.success('盘点完成'); fetchData() } else ElMessage.error(res.message) }).catch(() => {}) }
const handleDelete = (row) => { ElMessageBox.confirm('确定删除？', '提示').then(async () => { const res = await api.stockCheck.delete(row.id); if (res.code === 200) { ElMessage.success('删除成功'); fetchData() } }).catch(() => {}) }
onMounted(() => { fetchBaseData(); fetchData() })
</script>
<style lang="scss" scoped>.stock-check-page { .card-header { display: flex; justify-content: space-between; align-items: center; } .text-danger { color: #f56c6c; } }</style>
