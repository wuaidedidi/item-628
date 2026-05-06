<template>
  <div class="profile-page">
    <div class="page-title">个人中心</div>
    <el-row :gutter="20">
      <el-col :span="8">
        <el-card shadow="hover">
          <div class="profile-header">
            <el-avatar :size="80" :icon="UserFilled" />
            <h3>{{ userStore.nickname }}</h3>
            <p>@{{ userStore.username }}</p>
            <el-tag :type="userStore.isAdmin ? 'danger' : 'info'" size="small">{{ userStore.isAdmin ? '管理员' : '普通用户' }}</el-tag>
          </div>
        </el-card>
      </el-col>
      <el-col :span="16">
        <el-card shadow="hover">
          <template #header><span class="title">基本信息</span></template>
          <el-form ref="profileFormRef" :model="profileForm" :rules="profileRules" label-width="80px">
            <el-form-item label="昵称" prop="nickname"><el-input v-model="profileForm.nickname" /></el-form-item>
            <el-form-item label="邮箱" prop="email"><el-input v-model="profileForm.email" /></el-form-item>
            <el-form-item label="电话" prop="phone"><el-input v-model="profileForm.phone" /></el-form-item>
            <el-form-item><el-button type="primary" :loading="profileLoading" @click="handleUpdateProfile">保存修改</el-button></el-form-item>
          </el-form>
        </el-card>
        <el-card shadow="hover" style="margin-top: 20px">
          <template #header><span class="title">修改密码</span></template>
          <el-form ref="passwordFormRef" :model="passwordForm" :rules="passwordRules" label-width="100px">
            <el-form-item label="原密码" prop="oldPassword"><el-input v-model="passwordForm.oldPassword" type="password" show-password /></el-form-item>
            <el-form-item label="新密码" prop="newPassword"><el-input v-model="passwordForm.newPassword" type="password" show-password /></el-form-item>
            <el-form-item label="确认密码" prop="confirmPassword"><el-input v-model="passwordForm.confirmPassword" type="password" show-password /></el-form-item>
            <el-form-item><el-button type="primary" :loading="passwordLoading" @click="handleUpdatePassword">修改密码</el-button></el-form-item>
          </el-form>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>
<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { UserFilled } from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'
import api from '@/api'
const userStore = useUserStore()
const profileFormRef = ref(null), passwordFormRef = ref(null)
const profileLoading = ref(false), passwordLoading = ref(false)
const profileForm = reactive({ nickname: '', email: '', phone: '' })
const passwordForm = reactive({ oldPassword: '', newPassword: '', confirmPassword: '' })
const profileRules = { 
  nickname: [{ required: true, message: '请输入昵称', trigger: 'blur' }],
  email: [{ type: 'email', message: '请输入正确的邮箱格式', trigger: 'blur' }],
  phone: [{ pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }]
}
const validateConfirmPassword = (rule, value, callback) => { if (value !== passwordForm.newPassword) callback(new Error('两次密码不一致')); else callback() }
const passwordRules = { oldPassword: [{ required: true, message: '请输入原密码', trigger: 'blur' }], newPassword: [{ required: true, message: '请输入新密码', trigger: 'blur' }, { min: 6, message: '密码至少6位', trigger: 'blur' }], confirmPassword: [{ required: true, message: '请确认密码', trigger: 'blur' }, { validator: validateConfirmPassword, trigger: 'blur' }] }
const fetchProfile = async () => { const res = await api.user.getProfile(); if (res.code === 200) { Object.assign(profileForm, { nickname: res.data.nickname, email: res.data.email, phone: res.data.phone }) } }
const handleUpdateProfile = async () => { if (!profileFormRef.value) return; await profileFormRef.value.validate(async (valid) => { if (valid) { profileLoading.value = true; try { const res = await api.user.updateProfile(profileForm); if (res.code === 200) { ElMessage.success('修改成功'); userStore.setUserInfo({ ...userStore.userInfo, ...profileForm }) } else ElMessage.error(res.message) } finally { profileLoading.value = false } } }) }
const handleUpdatePassword = async () => { if (!passwordFormRef.value) return; await passwordFormRef.value.validate(async (valid) => { if (valid) { passwordLoading.value = true; try { const res = await api.user.updatePassword({ oldPassword: passwordForm.oldPassword, newPassword: passwordForm.newPassword }); if (res.code === 200) { ElMessage.success('密码修改成功'); Object.assign(passwordForm, { oldPassword: '', newPassword: '', confirmPassword: '' }) } else ElMessage.error(res.message) } finally { passwordLoading.value = false } } }) }
onMounted(() => { fetchProfile() })
</script>
<style lang="scss" scoped>.profile-page { .profile-header { text-align: center; padding: 20px; h3 { margin: 16px 0 4px; font-size: 20px; } p { color: #909399; margin-bottom: 12px; } } }</style>
