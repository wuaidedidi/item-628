<template>
  <div class="log-page">
    <div class="page-title">操作日志</div>
    <div class="search-form">
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="模块"><el-select v-model="searchForm.module" placeholder="全部模块" clearable style="width: 130px"><el-option label="用户管理" value="用户管理" /><el-option label="仓库管理" value="仓库管理" /><el-option label="分类管理" value="分类管理" /><el-option label="商品管理" value="商品管理" /><el-option label="库存管理" value="库存管理" /><el-option label="入库管理" value="入库管理" /><el-option label="出库管理" value="出库管理" /><el-option label="盘点管理" value="盘点管理" /></el-select></el-form-item>
        <el-form-item label="关键词"><el-input v-model="searchForm.keyword" placeholder="用户名/操作" clearable style="width: 180px" /></el-form-item>
        <el-form-item><el-button type="primary" @click="handleSearch">搜索</el-button><el-button @click="handleReset">重置</el-button></el-form-item>
      </el-form>
    </div>
    <el-card shadow="hover">
      <template #header><div class="card-header"><span class="title">日志列表</span><el-button type="danger" @click="handleClear">清空日志</el-button></div></template>
      <el-table :data="tableData" v-loading="loading">
        <el-table-column prop="username" label="用户" width="100" />
        <el-table-column prop="module" label="模块" width="120" />
        <el-table-column prop="operation" label="操作" min-width="200" />
        <el-table-column prop="ip" label="IP地址" width="130" />
        <el-table-column prop="status" label="状态" width="80"><template #default="{ row }"><el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small">{{ row.status === 1 ? '成功' : '失败' }}</el-tag></template></el-table-column>
        <el-table-column prop="costTime" label="耗时(ms)" width="100" align="center" />
        <el-table-column prop="createTime" label="时间" width="170" />
      </el-table>
      <el-pagination v-model:current-page="pagination.pageNum" v-model:page-size="pagination.pageSize" :total="pagination.total" layout="total, prev, pager, next" background style="margin-top: 20px" @change="fetchData" />
    </el-card>
  </div>
</template>
<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import api from '@/api'
const loading = ref(false), tableData = ref([])
const searchForm = reactive({ module: '', keyword: '' })
const pagination = reactive({ pageNum: 1, pageSize: 10, total: 0 })
const fetchData = async () => { loading.value = true; try { const res = await api.log.page({ pageNum: pagination.pageNum, pageSize: pagination.pageSize, ...searchForm }); if (res.code === 200) { tableData.value = res.data.records; pagination.total = res.data.total } } finally { loading.value = false } }
const handleSearch = () => { pagination.pageNum = 1; fetchData() }
const handleReset = () => { Object.assign(searchForm, { module: '', keyword: '' }); handleSearch() }
const handleClear = () => { ElMessageBox.confirm('确定清空所有日志？此操作不可恢复！', '警告', { type: 'warning' }).then(async () => { const res = await api.log.clear(); if (res.code === 200) { ElMessage.success('日志已清空'); fetchData() } }).catch(() => {}) }
onMounted(() => { fetchData() })
</script>
<style lang="scss" scoped>.log-page { .card-header { display: flex; justify-content: space-between; align-items: center; } }</style>
