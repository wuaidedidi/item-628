<template>
  <div class="category-page">
    <div class="page-title">分类管理</div>
    
    <el-row :gutter="20">
      <el-col :span="10">
        <el-card shadow="hover">
          <template #header>
            <div class="card-header">
              <span class="title">分类树</span>
              <el-button type="primary" :icon="Plus" size="small" @click="handleAdd(null)">新增根分类</el-button>
            </div>
          </template>
          <el-tree
            ref="treeRef"
            :data="treeData"
            :props="{ label: 'name', children: 'children' }"
            node-key="id"
            highlight-current
            default-expand-all
            @node-click="handleNodeClick"
          >
            <template #default="{ node, data }">
              <div class="tree-node">
                <span>{{ data.name }}</span>
                <span class="tree-actions">
                  <el-button type="primary" link size="small" @click.stop="handleAdd(data)">添加</el-button>
                  <el-button type="primary" link size="small" @click.stop="handleEdit(data)">编辑</el-button>
                  <el-button type="danger" link size="small" @click.stop="handleDelete(data)">删除</el-button>
                </span>
              </div>
            </template>
          </el-tree>
        </el-card>
      </el-col>
      
      <el-col :span="14">
        <el-card shadow="hover">
          <template #header>
            <div class="card-header">
              <span class="title">分类详情</span>
            </div>
          </template>
          <el-descriptions v-if="selectedCategory" :column="2" border>
            <el-descriptions-item label="分类ID">{{ selectedCategory.id }}</el-descriptions-item>
            <el-descriptions-item label="分类名称">{{ selectedCategory.name }}</el-descriptions-item>
            <el-descriptions-item label="父分类ID">{{ selectedCategory.parentId || '无' }}</el-descriptions-item>
            <el-descriptions-item label="排序">{{ selectedCategory.sort }}</el-descriptions-item>
            <el-descriptions-item label="状态">
              <el-tag :type="selectedCategory.status === 1 ? 'success' : 'danger'">
                {{ selectedCategory.status === 1 ? '启用' : '停用' }}
              </el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="创建时间">{{ selectedCategory.createTime }}</el-descriptions-item>
          </el-descriptions>
          <el-empty v-else description="请选择一个分类" />
        </el-card>
      </el-col>
    </el-row>
    
    <!-- 对话框 -->
    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑分类' : '新增分类'" width="500px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="父分类">
          <el-tree-select
            v-model="form.parentId"
            :data="treeDataWithRoot"
            :props="{ label: 'name', children: 'children', value: 'id' }"
            check-strictly
            clearable
            style="width: 100%"
            placeholder="选择父分类（不选则为根分类）"
          />
        </el-form-item>
        <el-form-item label="分类名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入分类名称" />
        </el-form-item>
        <el-form-item label="排序" prop="sort">
          <el-input-number v-model="form.sort" :min="0" style="width: 100%" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-select v-model="form.status" style="width: 100%">
            <el-option label="启用" :value="1" />
            <el-option label="停用" :value="0" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import api from '@/api'

const treeRef = ref(null)
const formRef = ref(null)
const treeData = ref([])
const selectedCategory = ref(null)
const dialogVisible = ref(false)
const isEdit = ref(false)
const submitLoading = ref(false)

const form = reactive({ id: null, parentId: 0, name: '', sort: 0, status: 1 })

const rules = {
  name: [{ required: true, message: '请输入分类名称', trigger: 'blur' }]
}

const treeDataWithRoot = computed(() => [{ id: 0, name: '根分类', children: treeData.value }])

const fetchData = async () => {
  const res = await api.category.tree()
  if (res.code === 200) {
    treeData.value = res.data
  }
}

const handleNodeClick = (data) => {
  selectedCategory.value = data
}

const handleAdd = (parent) => {
  isEdit.value = false
  Object.assign(form, { id: null, parentId: parent?.id || 0, name: '', sort: 0, status: 1 })
  dialogVisible.value = true
}

const handleEdit = (data) => {
  isEdit.value = true
  Object.assign(form, data)
  dialogVisible.value = true
}

const handleSubmit = async () => {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (valid) {
      submitLoading.value = true
      try {
        const res = await api.category.save(form)
        if (res.code === 200) {
          ElMessage.success(isEdit.value ? '更新成功' : '新增成功')
          dialogVisible.value = false
          fetchData()
        } else {
          ElMessage.error(res.message)
        }
      } finally {
        submitLoading.value = false
      }
    }
  })
}

const handleDelete = (data) => {
  ElMessageBox.confirm('确定要删除该分类吗？', '提示', { type: 'warning' })
    .then(async () => {
      const res = await api.category.delete(data.id)
      if (res.code === 200) {
        ElMessage.success('删除成功')
        fetchData()
        if (selectedCategory.value?.id === data.id) {
          selectedCategory.value = null
        }
      } else {
        ElMessage.error(res.message)
      }
    }).catch(() => {})
}

onMounted(() => { fetchData() })
</script>

<style lang="scss" scoped>
.category-page {
  .tree-node {
    flex: 1;
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding-right: 8px;
    
    .tree-actions {
      opacity: 0;
      transition: opacity 0.2s;
    }
    
    &:hover .tree-actions {
      opacity: 1;
    }
  }
}
</style>
