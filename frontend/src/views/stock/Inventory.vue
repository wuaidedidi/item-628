<template>
  <div class="inventory-page">
    <div class="page-title">库存查询</div>
    <div class="search-form">
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="仓库"><el-select v-model="searchForm.warehouseId" placeholder="全部" clearable style="width: 150px"><el-option v-for="w in warehouses" :key="w.id" :label="w.name" :value="w.id" /></el-select></el-form-item>
        <el-form-item label="关键词"><el-input v-model="searchForm.keyword" placeholder="商品名称/编码" clearable style="width: 180px" /></el-form-item>
        <el-form-item><el-button type="primary" @click="handleSearch">搜索</el-button><el-button @click="handleReset">重置</el-button></el-form-item>
      </el-form>
    </div>
    <el-card shadow="hover">
      <template #header><div class="card-header"><span class="title">库存列表</span></div></template>
      <el-table :data="tableData" v-loading="loading">
        <el-table-column prop="productCode" label="商品编码" width="120" />
        <el-table-column prop="productName" label="商品名称" min-width="150" />
        <el-table-column prop="warehouseName" label="仓库" width="150" />
        <el-table-column prop="productUnit" label="单位" width="80" align="center" />
        <el-table-column prop="quantity" label="库存数量" width="120" align="center">
          <template #default="{ row }">
            <el-tag :type="row.quantity <= row.warningStock ? 'danger' : 'success'" size="small">{{ row.quantity }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="warningStock" label="预警值" width="100" align="center" />
        <el-table-column prop="updateTime" label="更新时间" width="170" />
      </el-table>
      <el-pagination v-model:current-page="pagination.pageNum" v-model:page-size="pagination.pageSize" :total="pagination.total" layout="total, prev, pager, next" background style="margin-top: 20px" @change="fetchData" />
    </el-card>
  </div>
</template>
<script setup>
import { ref, reactive, onMounted } from 'vue'
import api from '@/api'
const loading = ref(false), tableData = ref([]), warehouses = ref([])
const searchForm = reactive({ warehouseId: null, keyword: '' })
const pagination = reactive({ pageNum: 1, pageSize: 10, total: 0 })
const fetchWarehouses = async () => { const res = await api.warehouse.list({ status: 1 }); warehouses.value = res.data || [] }
const fetchData = async () => { loading.value = true; try { const res = await api.inventory.page({ pageNum: pagination.pageNum, pageSize: pagination.pageSize, ...searchForm }); if (res.code === 200) { tableData.value = res.data.records; pagination.total = res.data.total } } finally { loading.value = false } }
const handleSearch = () => { pagination.pageNum = 1; fetchData() }
const handleReset = () => { Object.assign(searchForm, { warehouseId: null, keyword: '' }); handleSearch() }
onMounted(() => { fetchWarehouses(); fetchData() })
</script>
<style lang="scss" scoped>.inventory-page { .card-header { display: flex; justify-content: space-between; align-items: center; } }</style>
