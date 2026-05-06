<template>
  <div class="user-page">
    <div class="page-title">用户管理</div>
    <div class="search-form">
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="关键词"><el-input v-model="searchForm.keyword" placeholder="用户名/昵称" clearable style="width: 180px" /></el-form-item>
        <el-form-item label="状态"><el-select v-model="searchForm.status" placeholder="全部" clearable style="width: 100px"><el-option label="启用" :value="1" /><el-option label="停用" :value="0" /></el-select></el-form-item>
        <el-form-item><el-button type="primary" @click="handleSearch">搜索</el-button><el-button @click="handleReset">重置</el-button></el-form-item>
      </el-form>
    </div>
    <el-card shadow="hover">
      <template #header><div class="card-header"><span class="title">用户列表</span><el-button type="primary" @click="handleAdd">新增用户</el-button></div></template>
      <el-table :data="tableData" v-loading="loading">
        <el-table-column prop="username" label="用户名" width="120" />
        <el-table-column prop="nickname" label="昵称" width="120" />
        <el-table-column prop="email" label="邮箱" min-width="180" />
        <el-table-column prop="phone" label="电话" width="130" />
        <el-table-column prop="role" label="角色" width="100"><template #default="{ row }"><el-tag :type="row.role === 1 ? 'danger' : 'info'" size="small">{{ row.role === 1 ? '管理员' : '普通用户' }}</el-tag></template></el-table-column>
        <el-table-column prop="status" label="状态" width="80"><template #default="{ row }"><el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small">{{ row.status === 1 ? '启用' : '停用' }}</el-tag></template></el-table-column>
        <el-table-column label="操作" width="220" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="handleEdit(row)">编辑</el-button>
            <el-button type="warning" link size="small" @click="handleResetPwd(row)">重置密码</el-button>
            <el-button :type="row.status === 1 ? 'warning' : 'success'" link size="small" @click="handleToggleStatus(row)">{{ row.status === 1 ? '停用' : '启用' }}</el-button>
            <el-button type="danger" link size="small" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-pagination v-model:current-page="pagination.pageNum" v-model:page-size="pagination.pageSize" :total="pagination.total" layout="total, prev, pager, next" background style="margin-top: 20px" @change="fetchData" />
    </el-card>
    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑用户' : '新增用户'" width="500px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="用户名" prop="username"><el-input v-model="form.username" :disabled="isEdit" /></el-form-item>
        <el-form-item label="昵称" prop="nickname"><el-input v-model="form.nickname" /></el-form-item>
        <el-form-item v-if="!isEdit" label="密码" prop="password"><el-input v-model="form.password" type="password" show-password /></el-form-item>
        <el-form-item label="邮箱" prop="email"><el-input v-model="form.email" /></el-form-item>
        <el-form-item label="电话" prop="phone"><el-input v-model="form.phone" /></el-form-item>
        <el-form-item label="角色"><el-select v-model="form.role" style="width: 100%"><el-option label="管理员" :value="1" /><el-option label="普通用户" :value="0" /></el-select></el-form-item>
        <el-form-item label="状态"><el-select v-model="form.status" style="width: 100%"><el-option label="启用" :value="1" /><el-option label="停用" :value="0" /></el-select></el-form-item>
      </el-form>
      <template #footer><el-button @click="dialogVisible = false">取消</el-button><el-button type="primary" :loading="submitLoading" @click="handleSubmit">确定</el-button></template>
    </el-dialog>
  </div>
</template>
<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import api from '@/api'
const loading = ref(false), submitLoading = ref(false), dialogVisible = ref(false), isEdit = ref(false), formRef = ref(null)
const tableData = ref([])
const searchForm = reactive({ keyword: '', status: null })
const pagination = reactive({ pageNum: 1, pageSize: 10, total: 0 })
const form = reactive({ id: null, username: '', nickname: '', password: '', email: '', phone: '', role: 0, status: 1 })
const rules = { 
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }], 
  nickname: [{ required: true, message: '请输入昵称', trigger: 'blur' }], 
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }],
  email: [{ type: 'email', message: '请输入正确的邮箱格式', trigger: 'blur' }],
  phone: [{ pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }]
}
const fetchData = async () => { loading.value = true; try { const res = await api.user.page({ pageNum: pagination.pageNum, pageSize: pagination.pageSize, ...searchForm }); if (res.code === 200) { tableData.value = res.data.records; pagination.total = res.data.total } } finally { loading.value = false } }
const handleSearch = () => { pagination.pageNum = 1; fetchData() }
const handleReset = () => { Object.assign(searchForm, { keyword: '', status: null }); handleSearch() }
const handleAdd = () => { isEdit.value = false; Object.assign(form, { id: null, username: '', nickname: '', password: '', email: '', phone: '', role: 0, status: 1 }); dialogVisible.value = true }
const handleEdit = (row) => { isEdit.value = true; Object.assign(form, { ...row, password: '' }); dialogVisible.value = true }
const handleSubmit = async () => { if (!formRef.value) return; await formRef.value.validate(async (valid) => { if (valid) { submitLoading.value = true; try { const res = await api.user.save(form); if (res.code === 200) { ElMessage.success(isEdit.value ? '更新成功' : '新增成功'); dialogVisible.value = false; fetchData() } else ElMessage.error(res.message) } finally { submitLoading.value = false } } }) }
const handleResetPwd = (row) => { ElMessageBox.prompt('请输入新密码', '重置密码', { inputPattern: /.{6,}/, inputErrorMessage: '密码至少6位' }).then(async ({ value }) => { const res = await api.user.resetPassword(row.id, { newPassword: value }); if (res.code === 200) ElMessage.success('密码重置成功'); else ElMessage.error(res.message) }).catch(() => {}) }
const handleToggleStatus = async (row) => { const res = await api.user.updateStatus(row.id, { status: row.status === 1 ? 0 : 1 }); if (res.code === 200) { ElMessage.success('状态更新成功'); fetchData() } else ElMessage.error(res.message) }
const handleDelete = (row) => { ElMessageBox.confirm('确定删除？', '提示').then(async () => { const res = await api.user.delete(row.id); if (res.code === 200) { ElMessage.success('删除成功'); fetchData() } else ElMessage.error(res.message) }).catch(() => {}) }
onMounted(() => { fetchData() })
</script>
<style lang="scss" scoped>.user-page { .card-header { display: flex; justify-content: space-between; align-items: center; } }</style>
